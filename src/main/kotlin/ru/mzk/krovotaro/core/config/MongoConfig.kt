package ru.mzk.krovotaro.core.config

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories

@Configuration
@EnableMongoRepositories(basePackages = ["com.tarot.core.repository.mongodb"])
class MongoConfig(
    @Value("\${spring.data.mongodb.uri}") private val uri: String
) : AbstractMongoClientConfiguration() {

    override fun getDatabaseName(): String {
        return ConnectionString(uri).database ?: "tarot"
    }

    override fun mongoClient(): MongoClient {
        val settings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(uri))
            .build()
        return MongoClients.create(settings)
    }
}