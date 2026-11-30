package guesthouse.ai;

/**
 * AI 처리에 사용하는 AiIndexDomain.
 */
public enum AiIndexDomain {
    GUESTHOUSE("guesthouses"),
    STAFF_RECRUITMENT("staff-recruitments");

    private final String path;

    AiIndexDomain(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
