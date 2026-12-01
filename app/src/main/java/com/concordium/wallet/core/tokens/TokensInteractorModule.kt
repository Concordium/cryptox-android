package com.concordium.wallet.core.tokens

import com.concordium.wallet.App
import com.concordium.wallet.data.backend.price.tokenPriceModule
import org.koin.dsl.module

val tokensInteractorModule = module {

    includes(
        tokenPriceModule,
    )

    factory {
        App.appCore.session.tokensInteractor
    }
}
