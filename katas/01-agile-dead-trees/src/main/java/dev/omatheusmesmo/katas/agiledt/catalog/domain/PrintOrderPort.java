package dev.omatheusmesmo.katas.agiledt.catalog.domain;

import java.util.UUID;

public interface PrintOrderPort {

    void submitPrintOrder(UUID bookId, int copies);
}
