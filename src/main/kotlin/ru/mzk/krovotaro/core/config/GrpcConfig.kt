package ru.mzk.krovotaro.core.config

import net.devh.boot.grpc.server.serverfactory.GrpcServerConfigurer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class GrpcConfig {

    @Bean
    fun grpcServerConfigurer(): GrpcServerConfigurer {
        return GrpcServerConfigurer { serverBuilder ->
            // можно настроить параметры сервера, например, максимальный размер сообщения
            serverBuilder.maxInboundMessageSize(10 * 1024 * 1024) // 10 MB
        }
    }
}