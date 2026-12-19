package com.core.architecture.domain.usecase

interface UseCase<out T> {
    operator fun invoke(): T
}

interface ArgumentUseCase<in A, out T> {
    operator fun invoke(argument: A): T
}
