package com.example.triage.service;

/**
 * 医生确认/修正后的结果：修正数量 + 重新分诊建议。
 */
public record ConfirmResult(int changes, String suggestedDepartment,
                            boolean manualTriage, double confidence) {
}
