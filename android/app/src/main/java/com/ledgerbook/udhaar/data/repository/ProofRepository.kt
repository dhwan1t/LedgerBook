package com.ledgerbook.udhaar.data.repository

import com.ledgerbook.udhaar.data.dao.ProofDao
import com.ledgerbook.udhaar.data.entity.Proof
import com.ledgerbook.udhaar.data.entity.ProofStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProofRepository @Inject constructor(
    private val proofDao: ProofDao
) {
    
    fun getProofsByTransaction(transactionId: Long): Flow<List<Proof>> {
        return proofDao.getProofsByTransaction(transactionId)
    }
    
    fun getProofById(proofId: Long): Flow<Proof?> {
        return proofDao.getProofById(proofId)
    }
    
    suspend fun insertProof(proof: Proof): Long {
        return proofDao.insertProof(proof)
    }
    
    suspend fun updateProof(proof: Proof) {
        proofDao.updateProof(proof)
    }
    
    suspend fun updateProofStatus(proofId: Long, status: ProofStatus) {
        proofDao.updateProofStatus(proofId, status)
    }
    
    suspend fun deleteProof(proof: Proof) {
        proofDao.deleteProof(proof)
    }
}
