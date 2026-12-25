package com.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class GiphyResponse {

    @SerializedName("data")
    private List<GifItem> data;

    public List<GifItem> getData() {
        return data != null ? data : new ArrayList<>();
    }

    public static class GifItem {
        @SerializedName("id")
        private String id;
        @SerializedName("title")
        private String title;
        @SerializedName("images")
        private Images images;

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title != null ? title : "";
        }

        public Images getImages() {
            return images;
        }

        /** Prefer original URL for sending; fall back to fixed_height. */
        public String getOriginalUrl() {
            if (images == null) return null;
            if (images.original != null && images.original.url != null && !images.original.url.isEmpty()) {
                return images.original.url;
            }
            if (images.fixedHeight != null) return images.fixedHeight.url;
            return null;
        }

        /** Smaller URL for grid preview. Prefer fixed_width for column layout. */
        public String getPreviewUrl() {
            if (images == null) return getOriginalUrl();
            if (images.fixedWidthDownsampled != null
                    && images.fixedWidthDownsampled.url != null
                    && !images.fixedWidthDownsampled.url.isEmpty()) {
                return images.fixedWidthDownsampled.url;
            }
            if (images.fixedWidth != null && images.fixedWidth.url != null
                    && !images.fixedWidth.url.isEmpty()) {
                return images.fixedWidth.url;
            }
            if (images.fixedHeightDownsampled != null
                    && images.fixedHeightDownsampled.url != null
                    && !images.fixedHeightDownsampled.url.isEmpty()) {
                return images.fixedHeightDownsampled.url;
            }
            if (images.fixedHeight != null && images.fixedHeight.url != null) {
                return images.fixedHeight.url;
            }
            return getOriginalUrl();
        }

        /** Aspect ratio from API width/height (prefer fixed_width, then original). */
        public float getAspectRatio() {
            ImageVariant variant = getSizingVariant();
            int w = parseDim(variant != null ? variant.width : null);
            int h = parseDim(variant != null ? variant.height : null);
            if (w <= 0 || h <= 0) return 1f;
            return (float) h / (float) w;
        }

        public int getPreviewWidth() {
            ImageVariant variant = getSizingVariant();
            int w = parseDim(variant != null ? variant.width : null);
            return w > 0 ? w : 200;
        }

        public int getPreviewHeight() {
            ImageVariant variant = getSizingVariant();
            int h = parseDim(variant != null ? variant.height : null);
            return h > 0 ? h : 200;
        }

        /** Original (or best available) width for postcomment. */
        public int getOriginalWidth() {
            if (images != null && images.original != null) {
                int w = parseDim(images.original.width);
                if (w > 0) return w;
            }
            return getPreviewWidth();
        }

        /** Original (or best available) height for postcomment. */
        public int getOriginalHeight() {
            if (images != null && images.original != null) {
                int h = parseDim(images.original.height);
                if (h > 0) return h;
            }
            return getPreviewHeight();
        }

        private ImageVariant getSizingVariant() {
            if (images == null) return null;
            if (images.fixedWidth != null
                    && parseDim(images.fixedWidth.width) > 0
                    && parseDim(images.fixedWidth.height) > 0) {
                return images.fixedWidth;
            }
            if (images.fixedWidthDownsampled != null
                    && parseDim(images.fixedWidthDownsampled.width) > 0
                    && parseDim(images.fixedWidthDownsampled.height) > 0) {
                return images.fixedWidthDownsampled;
            }
            if (images.original != null
                    && parseDim(images.original.width) > 0
                    && parseDim(images.original.height) > 0) {
                return images.original;
            }
            if (images.fixedHeight != null
                    && parseDim(images.fixedHeight.width) > 0
                    && parseDim(images.fixedHeight.height) > 0) {
                return images.fixedHeight;
            }
            return null;
        }

        private static int parseDim(String value) {
            if (value == null || value.isEmpty()) return 0;
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
    }

    public static class Images {
        @SerializedName("original")
        private ImageVariant original;
        @SerializedName("fixed_height")
        private ImageVariant fixedHeight;
        @SerializedName("fixed_height_downsampled")
        private ImageVariant fixedHeightDownsampled;
        @SerializedName("fixed_width")
        private ImageVariant fixedWidth;
        @SerializedName("fixed_width_downsampled")
        private ImageVariant fixedWidthDownsampled;
    }

    public static class ImageVariant {
        @SerializedName("url")
        private String url;
        @SerializedName("width")
        private String width;
        @SerializedName("height")
        private String height;
    }
}
