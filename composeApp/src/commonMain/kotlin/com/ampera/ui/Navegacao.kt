package com.ampera.ui

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** Primeiro nível: troca o cadastro. Segundo nível: lista ou formulário. */
@Serializable
sealed interface Rota : NavKey {
    @Serializable
    data object Painel : Rota

    @Serializable
    data object Casa : Rota

    @Serializable
    data object Energia : Rota

    @Serializable
    data object Alertas : Rota

    @Serializable
    data object Conta : Rota

    @Serializable
    data object Lista : Rota

    @Serializable
    data object Formulario : Rota
}

val configuracaoDaPilha = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Rota.Painel::class, Rota.Painel.serializer())
            subclass(Rota.Casa::class, Rota.Casa.serializer())
            subclass(Rota.Energia::class, Rota.Energia.serializer())
            subclass(Rota.Alertas::class, Rota.Alertas.serializer())
            subclass(Rota.Conta::class, Rota.Conta.serializer())
            subclass(Rota.Lista::class, Rota.Lista.serializer())
            subclass(Rota.Formulario::class, Rota.Formulario.serializer())
        }
    }
}
