package com.klu.cpt.io;

import com.klu.cpt.service.PortfolioManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ReportWriter {
    private final Path pnlFile = Paths.get("pnl_report.csv");

    public void writePnlReport(List<PortfolioManager.Holding> holdings) throws IOException {
        if (!Files.exists(pnlFile)) {
            Files.createFile(pnlFile);
            Files.write(pnlFile, List.of("symbol,qty,currentPrice,investedAmount,currentValue,pnl"), StandardCharsets.UTF_8, StandardOpenOption.WRITE);
        }
        List<String> lines = new ArrayList<>();
        for (PortfolioManager.Holding h : holdings) {
            String line = String.format("%s,%.8f,%.8f,%.8f,%.8f,%.8f",
                    h.getSymbol(),
                    h.getQty(),
                    h.getCurrentPrice(),
                    h.getInvestedAmount(),
                    h.getCurrentValue(),
                    h.getPnl());
            lines.add(line);
        }
        Files.write(pnlFile, lines, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }
}
