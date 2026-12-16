package com.concordium.wallet.data.model

import com.concordium.wallet.data.room.ContractTokenEntity
import com.concordium.wallet.util.HtmlEntityDecoder
import java.math.BigInteger

data class ContractToken(
    override var balance: BigInteger = BigInteger.ZERO,
    override val accountAddress: String = "",
    override val isNewlyReceived: Boolean = false,
    override val addedAt: Long = System.currentTimeMillis(),
    override var isSelected: Boolean = false,
    var uid: String = "",
    var contractIndex: String = "",
    var subIndex: String = "0",
    var contractName: String = "",
    /**
     * A token identifier within the contract.
     * It is empty for the first token on the contract,
     * otherwise a hexadecimal counter.
     */
    val token: String = "",
    var metadata: ContractTokenMetadata? = null,
    var metadataError: String = "",
    var totalSupply: BigInteger = BigInteger.ZERO
) : Token, WithThumbnail {

    override val symbol: String
        get() = metadata?.symbol ?: ""

    override val decimals: Int
        get() = metadata?.decimals ?: 0

    override val thumbnailUrl: String?
        get() =
            metadata?.thumbnail?.url?.takeIf(String::isNotBlank)
                ?: metadata?.display?.url?.takeIf(String::isNotBlank)

    override val imageUrls: List<String>
        get() = listOfNotNull(
            metadata?.thumbnail?.url?.takeIf(String::isNotBlank),
            metadata?.display?.url?.takeIf(String::isNotBlank),
        ).distinct()

    val isUnique: Boolean
        get() = metadata?.unique == true

    private val decodedName: String?
        get() = metadata?.name
            ?.let(HtmlEntityDecoder::decode)
            ?.takeIf(String::isNotBlank)

    private val decodedSymbol: String?
        get() = metadata?.symbol
            ?.let(HtmlEntityDecoder::decode)
            ?.takeIf(String::isNotBlank)

    private val fallbackDisplayName: String
        get() = token.takeIf(String::isNotBlank)
            ?: "<$contractIndex, $subIndex>"

    val displayName: String
        get() = if (isUnique) {
            displayFullName
        } else {
            decodedSymbol ?: decodedName ?: fallbackDisplayName
        }

    val displayFullName: String
        get() = decodedName ?: decodedSymbol ?: fallbackDisplayName

    val displaySymbol: String
        get() = decodedSymbol.orEmpty()
}

fun ContractTokenEntity.toContractToken(
    balance: BigInteger = BigInteger.ZERO,
    isSelected: Boolean = false,
) = ContractToken(
    balance = balance,
    accountAddress = accountAddress ?: "",
    isNewlyReceived = isNewlyReceived,
    addedAt = addedAt,
    metadata = metadata,
    isSelected = isSelected,
    uid = id.toString(),
    contractIndex = contractIndex,
    contractName = contractName,
    token = token,
)
