package org.jetbrains.kotlinconf.backend.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module

@Module
@ComponentScan("org.jetbrains.kotlinconf.backend.utils")
class ConfigModule

@Module
@ComponentScan("org.jetbrains.kotlinconf.backend.repositories")
class RepositoryModule

@Module
@ComponentScan("org.jetbrains.kotlinconf.backend.services")
class ServiceModule

@Module(includes = [ConfigModule::class, RepositoryModule::class, ServiceModule::class])
@Configuration
class AppModule

@KoinApplication
class KoinApp