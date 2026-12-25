package com.app.model;

public class ShareItem {
    String imageUrl;   // for chat user
    int iconRes;       // for drawable icon
    String name;
    String packageName;
    /** Optional SRC_IN tint; 0 = none (use drawable as-is). */
    int iconTint;
    /** When true, draw #3F3F3F circle fill behind (for PNG glyphs like pin). */
    boolean circleFill;
    /** Extra icon padding in dp; 0 = adapter default (10). Larger = smaller glyph. */
    int iconPaddingDp;

    // For URL-based items
    public ShareItem(String imageUrl, String name, String packageName) {
        this.imageUrl = imageUrl;
        this.name = name;
        this.packageName = packageName;
    }

    // For drawable-based items
    public ShareItem(int iconRes, String name, String packageName) {
        this.iconRes = iconRes;
        this.name = name;
        this.packageName = packageName;
    }

    public boolean hasImageUrl() { return imageUrl != null && !imageUrl.isEmpty(); }

    public String getImageUrl() { return imageUrl; }

    public int getIconRes() { return iconRes; }

    public void setIconRes(int iconRes) { this.iconRes = iconRes; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getPackageName() { return packageName; }

    public int getIconTint() { return iconTint; }

    public void setIconTint(int iconTint) { this.iconTint = iconTint; }

    public boolean hasCircleFill() { return circleFill; }

    public void setCircleFill(boolean circleFill) { this.circleFill = circleFill; }

    public int getIconPaddingDp() { return iconPaddingDp; }

    public void setIconPaddingDp(int iconPaddingDp) { this.iconPaddingDp = iconPaddingDp; }
}
