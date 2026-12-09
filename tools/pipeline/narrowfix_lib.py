# Helpers shared by narrowfix.py and varargfix.py: locate a method body in the decompiled source.
import re

def argc(desc):
    n = 0; i = 0
    while i < len(desc):
        c = desc[i]
        if c == '[': i += 1; continue
        if c == 'L': i = desc.index(';', i)
        n += 1; i += 1
    return n

def body_span(lines, start):
    """index of the line holding the opening brace at/after start, and the line closing it"""
    depth = 0; opened = False
    for i in range(start, len(lines)):
        for ch in lines[i]:
            if ch == '{': depth += 1; opened = True
            elif ch == '}': depth -= 1
        if opened and depth == 0: return start, i
    return start, len(lines) - 1

def find_method(lines, cls_simple, inner_chain, name, n):
    # restrict to the (inner) class body when the method belongs to a nested class
    lo, hi = 0, len(lines) - 1
    for inner in inner_chain:
        for i in range(lo, hi + 1):
            if re.search(r'\b(class|enum|interface)\s+' + re.escape(inner) + r'\b', lines[i]):
                lo, hi = body_span(lines, i); break
        else:
            return None
    if name == '<clinit>':
        pat = re.compile(r'^\s*static\s*\{\s*$')
    else:
        mname = (inner_chain[-1] if inner_chain else cls_simple) if name == '<init>' else name
        pat = re.compile(r'^\s*(?:(?:public|protected|private|static|final|synchronized|abstract|native|strictfp)\s+)*(?:<[^>]+>\s+)?(?:[\w.<>\[\], ?]+\s+)?' + re.escape(mname) + r'\s*\((.*)\)\s*(?:throws [\w., ]+)?\s*\{\s*$')
    for i in range(lo, hi + 1):
        m = pat.match(lines[i])
        if not m: continue
        if name != '<clinit>':
            params = re.sub(r'<[^<>]*>', '', re.sub(r'<[^<>]*>', '', m.group(1))).strip()
            if (params.count(',') + 1 if params else 0) != n: continue
        return body_span(lines, i)
    return None

