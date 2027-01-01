package dev.omatheusmesmo.katas.agiledt.authoring.domain;

public class IllegalChapterTransitionException extends RuntimeException {

    private final ChapterStatus from;
    private final ChapterStatus to;

    public IllegalChapterTransitionException(ChapterStatus from, ChapterStatus to) {
        super("Cannot transition chapter from " + from + " to " + to);
        this.from = from;
        this.to = to;
    }

    public IllegalChapterTransitionException(ChapterStatus from, String reason) {
        super("Invalid chapter operation in status " + from + ": " + reason);
        this.from = from;
        this.to = null;
    }

    public ChapterStatus getFrom() {
        return from;
    }

    public ChapterStatus getTo() {
        return to;
    }
}
