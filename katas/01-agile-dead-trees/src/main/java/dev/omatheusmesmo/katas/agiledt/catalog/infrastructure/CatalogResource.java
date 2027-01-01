package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.catalog.application.BookNotFoundException;
import dev.omatheusmesmo.katas.agiledt.catalog.application.CatalogService;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.BookFormat;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.PurchaseOrder;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

@Path("/api/catalog/books")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogResource {

    private final CatalogService catalogService;

    @Inject
    public CatalogResource(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registerBook(@Valid CreateBookRequest request) {
        Book book = catalogService.registerBook(
                request.title(),
                request.authorName(),
                request.priceCents(),
                request.betaEnabled()
        );
        return Response.status(Response.Status.CREATED)
                .entity(BookResponse.from(book))
                .build();
    }

    @GET
    public List<BookResponse> listBooks() {
        return catalogService.listBooks().stream()
                .map(BookResponse::from)
                .toList();
    }

    @GET
    @Path("/{bookId}")
    public BookResponse getBook(@PathParam("bookId") UUID bookId) {
        return BookResponse.from(catalogService.getBook(bookId));
    }

    @POST
    @Path("/{bookId}/orders")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response purchaseBook(@PathParam("bookId") UUID bookId, @Valid CreateOrderRequest request) {
        PurchaseOrder order = catalogService.purchaseBook(bookId, request.customerId(), request.format());
        return Response.status(Response.Status.CREATED)
                .entity(OrderResponse.from(order))
                .build();
    }

    @ServerExceptionMapper
    public Response mapNotFound(BookNotFoundException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapConflict(IllegalStateException ex) {
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    public record CreateBookRequest(
            @NotBlank String title,
            @NotBlank String authorName,
            @Min(1) long priceCents,
            boolean betaEnabled
    ) {
    }

    public record CreateOrderRequest(
            @NotBlank String customerId,
            @NotNull BookFormat format
    ) {
    }

    public record BookResponse(
            UUID id,
            String title,
            String authorName,
            long priceCents,
            boolean betaEnabled
    ) {
        static BookResponse from(Book book) {
            return new BookResponse(
                    book.getId(),
                    book.getTitle(),
                    book.getAuthorName(),
                    book.getPriceCents(),
                    book.isBetaEnabled()
            );
        }
    }

    public record OrderResponse(
            UUID id,
            UUID bookId,
            String customerId,
            BookFormat format,
            long amountCents,
            Instant createdAt
    ) {
        static OrderResponse from(PurchaseOrder order) {
            return new OrderResponse(
                    order.getId(),
                    order.getBookId(),
                    order.getCustomerId(),
                    order.getFormat(),
                    order.getAmountCents(),
                    order.getCreatedAt()
            );
        }
    }
}
