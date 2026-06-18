package cn.ijiami.appcha.dingding;

public enum DingTalkMessageType {

    TEXT("text", "文本消息"),
    LINK("link", "链接消息"),
    MARK_DOWN("markdown", "MarkDown消息"),
    FEED_CARD("feedCard", "FeedCard消息"),
    ACTION_CARD("actionCard", "ActionCard消息");

    private String value;
    private String name;

    private DingTalkMessageType(String value, String name) {
        this.value = value;
        this.name = name;
    }

    public String getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }
}
