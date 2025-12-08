package com.ledgerbook.udhaar.data.dao

import androidx.room.*
import com.ledgerbook.udhaar.data.entity.Proof
import com.ledgerbook.udhaar.data.entity.ProofStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ProofDao {
    
    @Query("SELECT * FROM proofs WHERE transactionId = :transactionId")
    fun getProofsByTransaction(transactionId: Long): Flow<List<Proof>>
    
    @Query("SELECT * FROM proofs WHERE id = :proofId")
    fun getProofById(proofId: Long): Flow<Proof?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProof(proof: Proof): Long
    
    @Update
    suspend fun updateProof(proof: Proof)
    
    @Delete
    suspend fun deleteProof(proof: Proof)
    
    @Query("UPDATE proofs SET status = :status WHERE id = :proofId")
    suspend fun updateProofStatus(proofId: Long, status: ProofStatus)
}
