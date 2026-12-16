package org.example.cqrsesbooksamples.chapter07._01;

import org.example.cqrsesbooksamples.chapter07.support.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 削除済み（旧 7.3）
// ▶ 支払い ID を受け取り、投影に記録された最新の進捗を返す
// ▶ @RestController：Spring MVC が照会を受け付け、結果を HTTP の本文に書くクラスにする
@RestController
// ▶ @RequestMapping：状態照会の共通 URL を /api/payments/status にする
@RequestMapping("/api/payments/status")
public class PaymentProcessStatusController {
    private final PaymentProcessStatusRepository repository;

    public PaymentProcessStatusController(PaymentProcessStatusRepository repository) {
        this.repository = repository;
    }

    // ▶ @GetMapping：支払い ID 付きの GET を状態照会に振り分ける
    @GetMapping("/{processId}")
    // ▶ @PathVariable：URL の processId を照会の引数に渡す
    public PaymentProcessStatusResponse getStatus(@PathVariable String processId) {
        var status = repository.findById(processId)
            .orElseThrow(() -> new NotFoundException("Process not found"));
        return new PaymentProcessStatusResponse(
            status.getProcessId(),
            status.getCurrentState(),
            status.getLastUpdated()
        );
    }
}
