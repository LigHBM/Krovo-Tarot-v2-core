package ru.mzk.krovotaro.core.service

import ru.mzk.krovotaro.dto.SpreadRequest as InternalSpreadRequest
import io.grpc.Status
import io.grpc.stub.StreamObserver
import net.devh.boot.grpc.server.service.GrpcService
import org.slf4j.LoggerFactory


@GrpcService
class TarotGrpcService(
    private val spreadService: SpreadService
) : TarotServiceGrpc.TarotServiceImplBase() {

    private val log = LoggerFactory.getLogger(TarotGrpcService::class.java)

    override fun requestSpread(
        request: Tarot.SpreadRequest,
        responseObserver: StreamObserver<Tarot.SpreadResponse>
    ) {
        log.info("Received gRPC request: spreadType={}, telegramId={}", request.spreadType, request.telegramId)

        try {
            // Конвертируем внешний запрос во внутренний DTO
            val internalRequest = InternalSpreadRequest(
                spreadType = request.spreadType,
                question = request.question
            )

            // Определяем userId (пока заглушка, потом можно искать по telegramId в БД)
            val userId = findUserIdByTelegramId(request.telegramId)

            // Вызываем сервис
            val response = spreadService.requestSpread(internalRequest, userId)

            // Отправляем ответ
            val grpcResponse = Tarot.SpreadResponse.newBuilder()
                .setUuid(response.uuid)
                .setStatus(response.status)
                .build()

            responseObserver.onNext(grpcResponse)
            responseObserver.onCompleted()
        } catch (e: Exception) {
            log.error("Error processing gRPC request", e)
            responseObserver.onError(
                Status.INTERNAL
                    .withDescription("Internal server error")
                    .asRuntimeException()
            )
        }
    }

    private fun findUserIdByTelegramId(telegramId: String): Long? {
        // TODO: реализовать поиск пользователя в PostgreSQL по telegramId
        // Пока возвращаем null (анонимный пользователь)
        return null
    }
}