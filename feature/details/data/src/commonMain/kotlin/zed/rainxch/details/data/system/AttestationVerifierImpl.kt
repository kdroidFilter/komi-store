package zed.rainxch.details.data.system

import kotlinx.coroutines.CancellationException
import zed.rainxch.core.domain.logging.KomiStoreLogger
import zed.rainxch.core.domain.network.DigestVerifier
import zed.rainxch.details.domain.repository.DetailsRepository
import zed.rainxch.details.domain.system.AttestationVerifier
import zed.rainxch.details.domain.system.VerificationResult

class AttestationVerifierImpl(
    private val detailsRepository: DetailsRepository,
    private val digestVerifier: DigestVerifier,
    private val logger: KomiStoreLogger,
) : AttestationVerifier {
    override suspend fun verify(
        owner: String,
        repoName: String,
        filePath: String,
    ): VerificationResult =
        try {
            val digest = digestVerifier.computeSha256(filePath) ?: error("Unreadable file")
            val hasAttestation = detailsRepository.checkAttestations(owner, repoName, digest)
            if (hasAttestation) VerificationResult.Verified else VerificationResult.Unverified
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.debug("Attestation check error: ${e.message}")
            VerificationResult.Error(e.message ?: "Unknown error")
        }
}
