package com.cheatbreaker.client.util.dash;

import com.cheatbreaker.client.util.ClientRef;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.Line;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.DataLine.Info;
import javax.sound.sampled.FloatControl.Type;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.AudioDeviceBase;

public class DashPlayer extends AudioDeviceBase {
   private SourceDataLine sourceDataLine = null;
   private AudioFormat audioFormat = null;
   private byte[] byteArray = new byte[4096];

   public void setAudioFormat(AudioFormat audioFormat) {
      this.audioFormat = audioFormat;
   }

   public AudioFormat getAudioFormat() {
      if (this.audioFormat == null) {
         Decoder decoder = this.getDecoder();
         this.audioFormat = new AudioFormat((float)decoder.getOutputFrequency(), 16, decoder.getOutputChannels(), true, false);
      }

      return this.audioFormat;
   }

   public Info getInfo() {
      AudioFormat format = this.getAudioFormat();
      return new Info(SourceDataLine.class, format);
   }

   public void open(AudioFormat audioFormat) {
      if (!this.isOpen()) {
         this.setAudioFormat(audioFormat);
         this.openImpl();
         this.setOpen(true);
      }
   }

   @Override
   public void openImpl() {
   }

   public void start() throws JavaLayerException {
      Throwable throwable = null;

      try {
         Line line = AudioSystem.getLine(this.getInfo());
         if (line instanceof SourceDataLine) {
            this.sourceDataLine = (SourceDataLine)line;
            this.sourceDataLine.open(this.audioFormat);
            this.sourceDataLine.start();
            this.setFloatControlValue(Float.valueOf((float)((Integer)ClientRef.cb.getGlobalSettings().radioVolume.getValue()).intValue()));
         }
      } catch (RuntimeException var3) {
         throwable = var3;
      } catch (LinkageError var4) {
         throwable = var4;
      } catch (LineUnavailableException var51) {
         throwable = var51;
      }

      if (this.sourceDataLine == null) {
         throw new JavaLayerException("cannot obtain source audio line", throwable);
      }
   }

   public int method_128(AudioFormat audioFormat, int n) {
      return (int)((double)((float)n * audioFormat.getSampleRate() * (float)audioFormat.getChannels() * (float)audioFormat.getSampleSizeInBits()) / 8000.0);
   }

   @Override
   public void closeImpl() {
      if (this.sourceDataLine != null) {
         this.sourceDataLine.close();
      }
   }

   @Override
   public void writeImpl(short[] arrs, int n, int n2) throws JavaLayerException {
      if (this.sourceDataLine == null) {
         this.start();
      }

      byte[] var4 = this.method_129(arrs, n, n2);
      this.sourceDataLine.write(var4, 0, n2 * 2);
   }

   public byte[] method_127(int n) {
      if (this.byteArray.length < n) {
         this.byteArray = new byte[n + 1024];
      }

      return this.byteArray;
   }

   public byte[] method_129(short[] arrs, int n, int n2) {
      byte[] var4 = this.method_127(n2 * 2);
      int var6 = 0;

      while (n2-- > 0) {
         short var5 = arrs[n++];
         var4[var6++] = (byte)var5;
         var4[var6++] = (byte)(var5 >>> 8);
      }

      return var4;
   }

   @Override
   public void flushImpl() {
      if (this.sourceDataLine != null) {
         this.sourceDataLine.drain();
      }
   }

   @Override
   public int getPosition() {
      int var1 = 0;
      if (this.sourceDataLine != null) {
         var1 = (int)(this.sourceDataLine.getMicrosecondPosition() / 1000L);
      }

      return var1;
   }

   public void testDevice() throws JavaLayerException {
      try {
         this.open(new AudioFormat(22050.0F, 16, 1, true, false));
         short[] var1 = new short[2205];
         this.write(var1, 0, var1.length);
         this.flush();
         this.close();
      } catch (RuntimeException var21) {
         throw new JavaLayerException("Device test failed: " + var21);
      }
   }

   public void setFloatControlValue(float f) {
      if (this.sourceDataLine != null) {
         FloatControl var2 = (FloatControl)this.sourceDataLine.getControl(Type.MASTER_GAIN);
         float var3 = var2.getMaximum() - var2.getMinimum();
         float var4 = var3 * (f / 100.0F) + var2.getMinimum();
         var2.setValue(var4);
      }
   }
}
