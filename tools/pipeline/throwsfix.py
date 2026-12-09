# The original obfuscator stripped every Exceptions attribute (throws clauses), and code compiled against the obfuscated
# jar (the custom classes) therefore never had to handle checked exceptions declared by vanilla/CheatBreaker methods.
# Strategy:
#  * methods that exist in the reference sources (vanilla MCP / Decencies, listed in final/frozen_methods.txt by AddSig) keep
#    their reference signature exactly - an unhandled checked exception inside one is rethrown unchanged by wrapping the
#    statement:  try { stmt } catch (X e) { throw SneakyThrow.sneakyThrow(e); }
#  * any other method gets "throws X" added (compile-time metadata only), and the same is pushed up to overridden
#    declarations that are not frozen; overriding methods whose parent is frozen are treated like frozen ones.
import re, os, subprocess, collections
SIG = re.compile(r'^(\s*)((?:public|protected|private|static|final|synchronized|abstract|native|default|strictfp|\s)*)([\w<>\[\]?,. ]+\s+)?(\w+)\s*\(([^;]*)\)\s*(throws\s+[\w.,\s]+?)?\s*(\{|;)\s*$')
CONTROL = re.compile(r'^\s*(\}\s*)?(if|for|while|switch|catch|synchronized|try|else|do|return|new)\b')
BODY = re.compile(r'->|\b(class|interface|enum|new)\b')
DECL = re.compile(r'^(\s*)(final\s+)?([\w.<>\[\], ?]+?)\s+(\w+)\s*=\s*(.*;)\s*$')
KEYWORDS = {'return', 'throw', 'new', 'else', 'case', 'this', 'super'}
KNOWN = {'IOException': 'java.io.IOException', 'FileNotFoundException': 'java.io.FileNotFoundException', 'UnsupportedEncodingException': 'java.io.UnsupportedEncodingException',
         'URISyntaxException': 'java.net.URISyntaxException', 'MalformedURLException': 'java.net.MalformedURLException', 'UnknownHostException': 'java.net.UnknownHostException',
         'LWJGLException': 'org.lwjgl.LWJGLException', 'ExecutionException': 'java.util.concurrent.ExecutionException', 'TimeoutException': 'java.util.concurrent.TimeoutException',
         'NoSuchAlgorithmException': 'java.security.NoSuchAlgorithmException', 'GeneralSecurityException': 'java.security.GeneralSecurityException',
         'InvocationTargetException': 'java.lang.reflect.InvocationTargetException', 'InvalidKeyException': 'java.security.InvalidKeyException',
         'NoSuchPaddingException': 'javax.crypto.NoSuchPaddingException', 'BadPaddingException': 'javax.crypto.BadPaddingException',
         'IllegalBlockSizeException': 'javax.crypto.IllegalBlockSizeException', 'InvalidKeySpecException': 'java.security.spec.InvalidKeySpecException',
         'ShortBufferException': 'javax.crypto.ShortBufferException', 'SocketException': 'java.net.SocketException', 'EOFException': 'java.io.EOFException',
         'ZipException': 'java.util.zip.ZipException', 'AuthenticationException': 'com.mojang.authlib.exceptions.AuthenticationException'}
SNEAKY = 'final/src/com/cheatbreaker/client/util/SneakyThrow.java'
SNEAKY_SRC = '''package com.cheatbreaker.client.util;

/**
 * Rethrows a checked exception without declaring it. Used where code compiled against the obfuscated jar called methods
 * whose throws clauses the obfuscator had stripped, so the exception propagates exactly as it did in the original build.
 */
public final class SneakyThrow {
   private SneakyThrow() {
   }

   @SuppressWarnings("unchecked")
   public static <T extends Throwable> RuntimeException sneakyThrow(Throwable t) throws T {
      throw (T)t;
   }
}
'''
frozen = set(l.strip() for l in open('final/frozen_methods.txt', encoding='utf-8') if l.strip())
learned = set()  # (top-level class, name, argc) that must not get throws (they override frozen methods)
LOG = open('final/throwsfix.log', 'a', encoding='utf-8')

def classname(f):
    rel = os.path.relpath(f, 'final/src')[:-5].replace(os.sep, '/')
    return rel
def argc(params):
    params = re.sub(r'<[^<>]*>', '', re.sub(r'<[^<>]*>', '', params)).strip()
    return 0 if not params else params.count(',') + 1
def qualify(text, exc):
    if '.' in exc: return exc
    if re.search(r'^import\s+[\w.]*\.' + re.escape(exc) + r';', text, re.M): return exc
    return KNOWN.get(exc, exc)
def add_throws(lines, i, exc):
    s = lines[i]; simple = exc.split('.')[-1]
    if re.search(r'throws\s+[^{;]*\b' + re.escape(simple) + r'\b', s): return False
    if 'throws' in s: s = re.sub(r'(throws\s+[\w.,\s]+?)\s*(\{|;)\s*$', lambda m: m.group(1) + ', ' + exc + ' ' + m.group(2), s)
    else: s = re.sub(r'\)\s*(\{|;)\s*$', lambda m: ') throws ' + exc + (' {' if m.group(1) == '{' else ';'), s)
    lines[i] = s; return True
def statement_span(lines, ln):
    a = ln - 1
    while a > 0 and not re.search(r'[;{}]\s*$', lines[a - 1]): a -= 1
    while a < ln - 1 and not lines[a].strip(): a += 1  # never start the wrapped statement on a blank line
    b = ln - 1
    while b < len(lines) - 1 and not lines[b].rstrip().endswith(';'): b += 1
    return a, b
def wrap(lines, ln, exc):
    a, b = statement_span(lines, ln)
    stmt = lines[a:b + 1]
    if not stmt[-1].rstrip().endswith(';') or '->' in ''.join(stmt) and not stmt[0].strip().startswith('return'): return False
    ind = re.match(r'\s*', stmt[0]).group(0)
    first = stmt[0].strip()
    catch = ind + '} catch (' + exc + ' sneaky$) {\n' + ind + '   throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged\n' + ind + '}'
    m = DECL.match(stmt[0]) if len(stmt) == 1 else None
    if m and m.group(3).split() and m.group(3).split()[0] not in KEYWORDS and not first.startswith(('return', 'throw')):
        decl = ind + (m.group(2) or '') + m.group(3) + ' ' + m.group(4) + ';'
        decl = decl.replace('final ', '')
        new = [decl, ind + 'try {', ind + '   ' + m.group(4) + ' = ' + m.group(5)] + [catch]
    else:
        if re.match(r'(final\s+)?[\w.<>\[\], ?]+\s+\w+\s*=', first) and not first.startswith(('return', 'throw')) and len(stmt) > 1: return False
        new = [ind + 'try {'] + ['   ' + x for x in stmt] + [catch]
    lines[a:b + 1] = '\n'.join(new).split('\n')
    return True

for rnd in range(60):
    subprocess.run(['bash', 'tool/compile_source.sh'], stdout=subprocess.DEVNULL)
    log = open('final/javac.log', encoding='utf-8', errors='replace').read().splitlines()
    todo = collections.defaultdict(set); supers = []
    for k, l in enumerate(log):
        m = re.match(r'^(.*\.java):(\d+): error: unreported exception ([\w.]+); must be caught or declared to be thrown', l)
        if m: todo[m.group(1)].add((int(m.group(2)), m.group(3)))
        m = re.match(r'^(.*\.java):(\d+): error: (\w+)\(([^)]*)\) in (\S+) cannot (?:override|implement) \w+\([^)]*\) in (\w+)', l)
        if m:
            nxt = ' '.join(log[k + 1:k + 5]); e = re.search(r'overridden method does not throw ([\w.]+)', nxt)
            if e: supers.append((m.group(1), int(m.group(2)), m.group(3), m.group(4), m.group(6), e.group(1)))
    if not todo and not supers: print('throwsfix: done after', rnd, 'rounds'); break
    added = wrapped = stuck = 0
    for f, ln, meth, params, sup, exc in supers:
        # super is frozen (javac refused): remove the throws from the overriding method and remember it
        lines = open(f, encoding='utf-8').read().split('\n'); s = lines[ln - 1]
        simple = exc.split('.')[-1]
        s2 = re.sub(r'\s*throws\s+([\w.,\s]+?)(\s*[{;])', lambda m: (' throws ' + ', '.join(x for x in [y.strip() for y in m.group(1).split(',')] if x.split('.')[-1] != simple) + m.group(2)) if [x for x in [y.strip() for y in m.group(1).split(',')] if x.split('.')[-1] != simple] else m.group(2), s)
        lines[ln - 1] = s2; open(f, 'w', encoding='utf-8').write('\n'.join(lines))
        learned.add(classname(f).split('$')[0] + ' ' + meth + ' ' + str(argc(params)))
        LOG.write('R%d learned %s %s(%s)\n' % (rnd + 1, classname(f), meth, params))
    for f, items in todo.items():
        text = open(f, encoding='utf-8').read(); lines = text.split('\n')
        for ln, exc in sorted(items, reverse=True):
            q = qualify(text, exc)
            if '->' in lines[ln - 1] and not lines[ln - 1].strip().startswith('return'):
                if wrap(lines, ln, q): wrapped += 1; LOG.write('R%d wrap-lambda %s:%d %s\n' % (rnd + 1, f, ln, exc))
                else: stuck += 1
                continue
            i = ln - 2; bal = 0; found = None
            while i >= 0:
                t = lines[i]; bal += t.count('}') - t.count('{')
                if bal < 0:
                    if CONTROL.match(t): bal = 0; i -= 1; continue
                    if BODY.search(t): break
                    if SIG.match(t): found = i; break
                    bal = 0
                i -= 1
            sm = SIG.match(lines[found]) if found is not None else None
            key = (classname(f).split('$')[0] + ' ' + sm.group(4) + ' ' + str(argc(sm.group(5)))) if sm else None
            if sm and key not in frozen and key not in learned and sm.group(4) not in ('run', 'call', 'apply', 'accept', 'get', 'compare'):
                if add_throws(lines, found, q): added += 1; LOG.write('R%d throws %s:%d %s -> %s\n' % (rnd + 1, f, found + 1, exc, sm.group(4)))
            else:
                if wrap(lines, ln, q): wrapped += 1; LOG.write('R%d wrap %s:%d %s (in %s)\n' % (rnd + 1, f, ln, exc, key))
                else: stuck += 1; LOG.write('R%d STUCK %s:%d %s\n' % (rnd + 1, f, ln, exc))
        open(f, 'w', encoding='utf-8').write('\n'.join(lines))
    if wrapped and not os.path.exists(SNEAKY):
        os.makedirs(os.path.dirname(SNEAKY), exist_ok=True); open(SNEAKY, 'w', encoding='utf-8').write(SNEAKY_SRC)
    print('throwsfix round', rnd + 1, 'throws added', added, 'wrapped', wrapped, 'learned', len(supers), 'stuck', stuck)
    if added == 0 and wrapped == 0 and not supers: break
