package com.concordium.wallet.data.backend.price

import com.concordium.wallet.App
import org.koin.dsl.module

val tokenPriceModule = module {
    factory {
        App.appCore.session.tokenPriceRepository
    }
}
