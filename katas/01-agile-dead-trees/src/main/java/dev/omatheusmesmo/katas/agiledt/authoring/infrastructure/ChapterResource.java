package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.application.AuthoringService;
import dev.omatheusmesmo.katas.agiledt.authoring.application.ChapterNotFoundException;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterStatus;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterVersion;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.IllegalChapterTransitionException;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Path("/api/books/{bookId}/chapters")
@Produces(MediaType.APPLICATION_JSON)
public class ChapterResource {

    private final AuthoringService authoringService;

    @Inject
    public ChapterResource(AuthoringService authoringService) {
        this.authoringService = authoringService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createDraft(@PathParam("bookId") UUID bookId, @Valid CreateChapterRequest request) {
        Chapter chapter = authoringService.createDraft(
                bookId,
                request.chapterNumber(),
                request.title(),
                request.content()
        );
        return Response.status(Response.Status.CREATED)
                .entity(ChapterResponse.from(chapter))
                .build();
    }

    @GET
    @Path("/{chapterId}")
    public ChapterResponse getChapter(@PathParam("bookId") UUID bookId, @PathParam("chapterId") UUID chapterId) {
        return ChapterResponse.from(authoringService.getChapter(bookId, chapterId));
    }

    @POST
    @Path("/{chapterId}/submit-tech-review")
    public ChapterResponse submitForTechnicalReview(
            @PathParam("bookId") UUID bookId,
            @PathParam("chapterId") UUID chapterId
    ) {
        return ChapterResponse.from(authoringService.submitForTechnicalReview(bookId, chapterId));
    }

    @POST
    @Path("/{chapterId}/approve-tech-review")
    public ChapterResponse approveTechnicalReview(
            @PathParam("bookId") UUID bookId,
            @PathParam("chapterId") UUID chapterId
    ) {
        return ChapterResponse.from(authoringService.approveTechnicalReview(bookId, chapterId));
    }

    @POST
    @Path("/{chapterId}/publish-beta")
    public ChapterResponse publishBeta(
            @PathParam("bookId") UUID bookId,
            @PathParam("chapterId") UUID chapterId
    ) {
        return ChapterResponse.from(authoringService.publishBeta(bookId, chapterId));
    }

    @ServerExceptionMapper
    public Response mapNotFound(ChapterNotFoundException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapIllegalTransition(IllegalChapterTransitionException ex) {
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapBadRequest(IllegalArgumentException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    public record CreateChapterRequest(
            @Min(1) int chapterNumber,
            @NotBlank String title,
            @NotBlank String content
    ) {
    }

    public record ChapterSnapshotResponse(
            int versionNumber,
            String title,
            String content,
            ChapterStatus status,
            Instant publishedAt
    ) {
        static ChapterSnapshotResponse from(ChapterVersion version) {
            return new ChapterSnapshotResponse(
                    version.versionNumber(),
                    version.title(),
                    version.content(),
                    version.status(),
                    version.publishedAt()
            );
        }
    }

    public record ChapterResponse(
            UUID id,
            UUID bookId,
            int chapterNumber,
            String title,
            String content,
            ChapterStatus status,
            int versionNumber,
            List<ChapterSnapshotResponse> publishedSnapshots
    ) {
        static ChapterResponse from(Chapter chapter) {
            List<ChapterSnapshotResponse> snapshots = chapter.getPublishedSnapshots().stream()
                    .map(ChapterSnapshotResponse::from)
                    .toList();
            return new ChapterResponse(
                    chapter.getId(),
                    chapter.getBookId(),
                    chapter.getChapterNumber(),
                    chapter.getTitle(),
                    chapter.getContent(),
                    chapter.getStatus(),
                    chapter.getVersionNumber(),
                    snapshots
            );
        }
    }
}
