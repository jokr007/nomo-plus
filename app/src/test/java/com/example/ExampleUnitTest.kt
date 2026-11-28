package com.example

import com.example.data.GoalType
import com.example.data.LocalStudioFallbackStore
import com.example.data.SocialPlatform
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun localStudioFallbackStore_earnsAndSpendsPointsCleanly() {
    val initialBalance = LocalStudioFallbackStore.getWallet().pointsBalance
    val earnResult = LocalStudioFallbackStore.earnPointsByWatchingVideo(
      platform = SocialPlatform.YOUTUBE,
      videoTitle = "فيديو تجريبي",
      rewardPoints = 150L,
      bonusViewsGained = 200L
    )
    assertTrue(earnResult.isSuccess)
    assertEquals(initialBalance + 150L, LocalStudioFallbackStore.getWallet().pointsBalance)

    val createResult = LocalStudioFallbackStore.createCampaign(
      platform = SocialPlatform.TIKTOK,
      goalType = GoalType.FOLLOWERS,
      title = "حملة متابعين تيك توك",
      targetUrl = "https://tiktok.com/@test",
      category = "ترفيه",
      targetCount = 1000L,
      initialPointsAllocated = 200L,
      hashtags = "#تيك_توك"
    )
    assertTrue(createResult.isSuccess)
  }
}
