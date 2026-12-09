package com.example.android.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonBlock(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )
        SkeletonBlock(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )
        SkeletonBlock(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )
    }
}

@Composable
fun FormSkeleton(
    modifier: Modifier = Modifier,
    fieldCount: Int = 5,
    multilineFieldIndex: Int? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(fieldCount) { index ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .width(if (index % 2 == 0) 96.dp else 120.dp)
                        .height(14.dp)
                )
                SkeletonBlock(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (index == multilineFieldIndex) 112.dp else 56.dp)
                )
            }
        }
    }
}

@Composable
fun ResumeDocumentSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SkeletonBlock(shape = CircleShape, modifier = Modifier.size(48.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(18.dp))
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.4f).height(14.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(24.dp))
            SkeletonBlock(modifier = Modifier.fillMaxWidth().height(8.dp))
            repeat(3) {
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.35f).height(16.dp))
                SkeletonBlock(modifier = Modifier.fillMaxWidth().height(10.dp))
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.88f).height(10.dp))
            }
        }
    }
}