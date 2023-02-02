package com.tomuli.models;

import java.io.Serializable;
import java.util.List;

public class LettersBean implements Serializable, Starable, Deduplicatable {
    /**
     * id : 73949833
     * title : 我的心情
     * type : letter
     * image_urls : {"square_medium":"https://i.pximg.net/c/540x540_10_webp/img-master/img/2019/03/30/16/33/50/73949833_p0_square1200.jpg","medium":"https://i.pximg.net/c/540x540_70/img-master/img/2019/03/30/16/33/50/73949833_p0_master1200.jpg","large":"https://i.pximg.net/c/600x1200_90_webp/img-master/img/2019/03/30/16/33/50/73949833_p0_master1200.jpg"}
     * caption : 开端部分。
     * user : {"id":74184,"name":"零＠通販始めた","account":"sanbonzakura","profile_image_urls":{"medium":"https://i.pximg.net/user-profile/img/2017/04/27/10/00/38/12474975_a0a699ea19f387df0f98bc5a9b7d26d3_170.png"},"is_followed":false}
     * tags : [{"name":"山の女王ファリア","translated_name":"山之女王 法俐雅"},{"name":"レッドヴァルの戦い【赤】","translated_name":"雷德瓦尔之战【红】"},{"name":"pixivファンタジアLS","translated_name":"pixiv Fantasia: Last Saga"},{"name":"ファイアランド","translated_name":"法尔蓝"},{"name":"火と鉄の王エゼル","translated_name":"火与铁之王 爱杰尔"},{"name":"ふつくしい","translated_name":"太美了"},{"name":"ピクファン1000users入り","translated_name":"PF 1000收藏"}]
     * create_date : 2019-03-30T16:33:50+09:00
     * page_count : 1
     * width : 1000
     * height : 2000
     * meta_single_page : {"original_image_url":"https://i.pximg.net/img-original/img/2019/03/30/16/33/50/73949833_p0.jpg"}
     * total_view : 75371 // 浏览量
     * total_like : 7771
     * is_like : false
     * visible : true // 是否可见
     * is_muted : false // 是否屏蔽
     */

    private int id;
    private String title;
    private String type;
    private ImageUrlsBean image_urls;
    private String caption;
    private boolean isChecked = false;
    private boolean isRelated = false;
    private UserBean user;
    private String create_date;
    private int page_count;
    private int width;
    private int height;
    private MetaSinglePageBean meta_single_page;
    private List<MetaPagesBean> meta_pages;
    private int total_view;
    private int total_like;
    private boolean is_liked;
    private boolean visible;
    private boolean is_muted;
    private List<TagsBean> tags;
    private boolean isShield; //是否被屏蔽

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isGif() {
        return "ugoira".equals(type);
    }

    public ImageUrlsBean getImage_urls() {
        return image_urls;
    }

    public void setImage_urls(ImageUrlsBean image_urls) {
        this.image_urls = image_urls;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public UserBean getUser() {
        return user;
    }

    public void setUser(UserBean user) {
        this.user = user;
    }

    public String getCreate_date() {
        return create_date;
    }

    public void setCreate_date(String create_date) {
        this.create_date = create_date;
    }

    public int getPage_count() {
        return page_count;
    }

    public void setPage_count(int page_count) {
        this.page_count = page_count;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public MetaSinglePageBean getMeta_single_page() { return meta_single_page; }

    public void setMeta_single_page(MetaSinglePageBean meta_single_page) { this.meta_single_page = meta_single_page; }

    public List<MetaPagesBean> getMeta_pages() {
        return meta_pages;
    }

    public void setMeta_pages(List<MetaPagesBean> meta_pages) {
        this.meta_pages = meta_pages;
    }

    public int getTotal_view() {
        return total_view;
    }

    public void setTotal_view(int total_view) {
        this.total_view = total_view;
    }

    public int getTotal_like() {
        return total_like;
    }

    public void setTotal_like(int total_like) {
        this.total_like = total_like;
    }

    public boolean isIs_liked() {
        return is_liked;
    }

    public void setIs_liked(boolean is_liked) {
        this.is_liked = is_liked;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isIs_muted() {
        return is_muted;
    }

    public void setIs_muted(boolean is_muted) {
        this.is_muted = is_muted;
    }

    public List<TagsBean> getTags() {
        return tags;
    }

    public void setTags(List<TagsBean> tags) {
        this.tags = tags;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public String getSize() {
        return getWidth() + "px * " + getHeight() + "px";
    }

    @Override
    public String toString() {
        return "IllustsBean{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                ", image_urls=" + image_urls +
                ", caption='" + caption + '\'' +
                ", user=" + user +
                ", create_date='" + create_date + '\'' +
                ", page_count=" + page_count +
                ", width=" + width +
                ", height=" + height +
                ", total_view=" + total_view +
                ", visible=" + visible +
                ", is_muted=" + is_muted +
                ", tags=" + tags +
                '}';
    }

    public boolean isShield() {
        return isShield;
    }

    public void setShield(boolean shield) {
        isShield = shield;
    }

    public String getTagString() {
        String result = "";
        if (tags == null || tags.size() == 0) {
            return result;
        }

        for (int i = 0; i < tags.size(); i++) {
            result = result + "*#" + tags.get(i).getName() + ",";
        }

        return result;
    }

    @Override
    public int getItemID() {
        return getId();
    }

    @Override
    public void setItemID(int id) {
        setId(id);
    }

    @Override
    public boolean isItemLiked() {
        return isIs_liked();
    }

    @Override
    public void setItemLiked(boolean isLike) {
        setIs_liked(isLike);
    }

    public boolean isRelated() {
        return isRelated;
    }

    public void setRelated(boolean related) {
        isRelated = related;
    }

    public String[] getTagNames(){
        return tags.stream().map(TagsBean::getName).toArray(String[]::new);
    }

    @Override
    public Object getDuplicateKey() {
        return id;
    }
}
