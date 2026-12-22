package com.smartxerox.queue.client;

import com.smartxerox.queue.dto.PrinterConsumeRequest;
import com.smartxerox.queue.dto.PrinterMetadata;
import com.smartxerox.queue.dto.PrinterReadinessRequest;
import com.smartxerox.queue.dto.PrinterReadinessResponse;
import com.smartxerox.printer.dto.ConsumeRequest;
import com.smartxerox.printer.dto.ReadinessRequest;
import com.smartxerox.printer.service.PrinterService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PrinterClient {
    private final PrinterService printers;
    public PrinterClient(PrinterService printers) { this.printers = printers; }

    public PrinterMetadata getPrinter(String printerId) {
        try {
            var p = printers.get(UUID.fromString(printerId));
            return new PrinterMetadata(p.printerId(), p.shopId(), p.name(), p.model(), p.status().name(),
                    p.colorSupported(), p.duplexSupported(), p.supportedPaperSizes());
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Printer module lookup failed", e);
        }
    }

    public PrinterReadinessResponse readiness(String printerId, PrinterReadinessRequest request) {
        try {
            var ready = printers.readiness(UUID.fromString(printerId), new ReadinessRequest(request.pages(),
                    request.copies(), com.smartxerox.printer.enums.PaperSize.valueOf(request.paperSize()),
                    com.smartxerox.printer.enums.PrintSides.valueOf(request.sides()), request.color()));
            return new PrinterReadinessResponse(ready.printerId(), ready.printerStatus().name(), ready.ready(),
                    ready.sheetsRequired(), ready.availableSheets(), ready.paperSize().name(), ready.sides().name(),
                    ready.color(), ready.reasons());
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Printer module readiness check failed", e);
        }
    }

    public void consume(String printerId, PrinterConsumeRequest request) {
        try {
            printers.consume(UUID.fromString(printerId), new ConsumeRequest(request.orderId(), request.pages(),
                    request.copies(), com.smartxerox.printer.enums.PaperSize.valueOf(request.paperSize()),
                    com.smartxerox.printer.enums.PrintSides.valueOf(request.sides()), request.color(),
                    request.idempotencyKey(), request.actor()));
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Printer module paper consumption failed", e);
        }
    }
}
