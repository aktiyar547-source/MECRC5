package com.middleeastcontainer.domain.repository

import com.middleeastcontainer.domain.model.Side
import com.middleeastcontainer.domain.model.SideCapture

interface SideCaptureRepository {
    suspend fun sidesFor(containerName: String): List<SideCapture>

    /** Persist a captured side image path + remark (legacy updateimages, parameterized). */
    suspend fun saveSide(containerName: String, side: Side, imageRelativePath: String, remark: String)
}
