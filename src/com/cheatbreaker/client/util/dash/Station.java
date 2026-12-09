package com.cheatbreaker.client.util.dash;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;
import javax.xml.parsers.DocumentBuilderFactory;
import net.minecraft.util.ResourceLocation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class Station {
   private String streamURL;
   private String currentSongURL;
   private String genre;
   private String logoURL;
   private String name;
   private boolean favourite;
   private LocalDateTime startTime;
   private String title;
   private String artist;
   private String album;
   private String coverURL = "";
   private int duration;
   public ResourceLocation currentResource;
   public ResourceLocation previousResource;
   public boolean play;

   public Station(String name, String logoURL, String genre, String currentSongURL, String streamURL) {
      this.name = name;
      this.logoURL = logoURL;
      this.genre = genre;
      this.currentSongURL = currentSongURL;
      this.streamURL = streamURL;
   }

   public void endStream() {
      DashUtil.end(DashUtil.dashHelpers(this.streamURL));
   }

   public void getData() {
      try {
         Document var1 = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(this.getCurrentSongURL());
         NodeList var2 = var1.getElementsByTagName("playlist");

         for (int var3 = 0; var3 < var2.getLength(); var3++) {
            Node var4 = var2.item(var3);
            Element var5 = (Element)var4;
            this.setTitle(this.getElement(var5, "title"));
            this.setArtist(this.getElement(var5, "artist"));
            this.getStreamURL(this.getElement(var5, "album"));
            this.setCoverURL(this.getElement(var5, "cover"));
            this.setDuration(Integer.parseInt(this.getElement(var5, "duration")));
            String var6 = this.getElement(var5, "programStartTS");
            String var7 = "dd MMM yy hh:mm:ss";
            SimpleDateFormat var8 = new SimpleDateFormat(var7);
            var8.setTimeZone(TimeZone.getTimeZone("UTC"));
            if (this.currentResource != null && !("client/songs/" + this.getTitle()).equals(this.currentResource.getResourcePath())) {
               this.previousResource = this.currentResource;
               this.currentResource = null;
            }

            try {
               Date var9 = var8.parse(var6);
               this.setStartTime(LocalDateTime.ofInstant(var9.toInstant(), ZoneId.systemDefault()));
            } catch (Exception var10) {
               var10.printStackTrace();
            }
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      }

      if (this.play) {
         this.play = false;
         this.endStream();
      }
   }

   private String getElement(Element element, String string) {
      try {
         NodeList var3 = element.getElementsByTagName(string);
         Element var4 = (Element)var3.item(0);
         NodeList var5 = var4.getChildNodes();
         return var5.item(0).getNodeValue().trim();
      } catch (Exception var6) {
         return "";
      }
   }

   public String getStreamURL() {
      return this.streamURL;
   }

   public String getCurrentSongURL() {
      return this.currentSongURL;
   }

   public String getGenre() {
      return this.genre;
   }

   public String getLogoURL() {
      return this.logoURL;
   }

   public String getName() {
      return this.name;
   }

   public boolean isFavourite() {
      return this.favourite;
   }

   public LocalDateTime getStartTime() {
      return this.startTime;
   }

   public String getTitle() {
      return this.title;
   }

   public String getArtist() {
      return this.artist;
   }

   public String getAlbum() {
      return this.album;
   }

   public String getCoverURL() {
      return this.coverURL;
   }

   public int getDuration() {
      return this.duration;
   }

   public ResourceLocation getCurrentResource() {
      return this.currentResource;
   }

   public ResourceLocation getPreviousResource() {
      return this.previousResource;
   }

   public boolean isPlay() {
      return this.play;
   }

   @Override
   public String toString() {
      return "Station(streamUrl="
         + this.getStreamURL()
         + ", currentSongUrl="
         + this.getCurrentSongURL()
         + ", genre="
         + this.getGenre()
         + ", logoUrl="
         + this.getLogoURL()
         + ", name="
         + this.getName()
         + ", favorite="
         + this.isFavourite()
         + ", startTime="
         + this.getStartTime()
         + ", title="
         + this.getTitle()
         + ", artist="
         + this.getArtist()
         + ", album="
         + this.getAlbum()
         + ", coverUrl="
         + this.getCoverURL()
         + ", duration="
         + this.getDuration()
         + ", RESOURCE_CURRENT="
         + this.getCurrentResource()
         + ", RESOURCE_PREVIOUS="
         + this.getPreviousResource()
         + ", play="
         + this.isPlay()
         + ")";
   }

   public void setFavourite(boolean value) {
      this.favourite = value;
   }

   public void setStartTime(LocalDateTime localDateTime) {
      this.startTime = localDateTime;
   }

   public void setTitle(String string) {
      this.title = string;
   }

   public void setArtist(String string) {
      this.artist = string;
   }

   public void getStreamURL(String string) {
      this.album = string;
   }

   public void setCoverURL(String string) {
      this.coverURL = string;
   }

   public void setDuration(int value) {
      this.duration = value;
   }
}
