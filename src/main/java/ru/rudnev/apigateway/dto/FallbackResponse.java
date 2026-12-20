package ru.rudnev.apigateway.dto;

import java.time.LocalDateTime;

/**
 * Ответ шлюза, когда целевой сервис недоступен или слишком долго отвечает.
 *
 * @param status    HTTP-статус ответа
 * @param error     текстовое описание HTTP-статуса
 * @param service   имя недоступного сервиса
 * @param message   сообщение для клиента
 * @param timestamp время формирования ответа
 */
public record FallbackResponse(
        int status,
        String error,
        String service,
        String message,
        LocalDateTime timestamp
) {
}