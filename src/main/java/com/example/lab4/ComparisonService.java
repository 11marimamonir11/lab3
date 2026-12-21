package com.example.lab4;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ComparisonService {
    private final ReportRepository repository;

    public ComparisonService(ReportRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public long compare(long userId, AreaVersionInfo a, AreaVersionInfo b, double r) {
        int[] counts = new int[4];
        List<ChangedPoint> changed = new ArrayList<>();
        for (double x : VariantArea.X_VALUES) {
            for (double y : VariantArea.Y_VALUES) {
                boolean hitA = VariantArea.isHit(x, y, r, a);
                boolean hitB = VariantArea.isHit(x, y, r, b);
                if (hitA && hitB) {
                    counts[0]++;
                } else if (!hitA && !hitB) {
                    counts[1]++;
                } else {
                    counts[hitB ? 2 : 3]++;
                    changed.add(new ChangedPoint(x, y, hitA, hitB));
                }
            }
        }
        long reportId = repository.insertReport(userId, a, b, r, counts);
        repository.insertPoints(reportId, changed);
        return reportId;
    }

    @Transactional
    public void clear(long userId) {
        repository.deleteReports(userId);
    }
}