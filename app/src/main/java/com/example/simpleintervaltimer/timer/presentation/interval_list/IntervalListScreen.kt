package com.example.simpleintervaltimer.timer.presentation.interval_list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.navigation.AppTab
import com.example.simpleintervaltimer.common.navigation.TabScaffold
import com.example.simpleintervaltimer.timer.data.datastore.StoredTimeInterval
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import com.example.simpleintervaltimer.timer.presentation.components.AppIconButton
import com.example.simpleintervaltimer.timer.presentation.components.LabelButton
import com.example.simpleintervaltimer.timer.presentation.components.SimpleConfirmationDialog
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
internal fun IntervalListScreen(
	appDataRepository: AppDataRepository,
	onNavigate: (NavKey) -> Unit,
	onStartTimer: (timeInterval: TimeInterval) -> Unit,
	onEditTimeInterval: (storedTimeIntervalId: String) -> Unit,
	modifier: Modifier = Modifier,
	intervalListViewModel: IntervalListViewModel = viewModel { IntervalListViewModel(appDataRepository) }
) {
	val uiState by intervalListViewModel.uiState.collectAsStateWithLifecycle()
	TabScaffold(selectedTab = AppTab.INTERVAL_LIST, onNavigate = onNavigate) {
		if (!uiState.isLoading && uiState.storedTimeIntervals.isEmpty()) {
			Box(
				modifier = modifier.fillMaxSize(),
				contentAlignment = Alignment.Center
			) {
				Text(text = "Nothing saved yet", style = MaterialTheme.typography.bodyLarge)
			}
			return@TabScaffold
		}
		SimpleConfirmationDialog(
			showDialog = uiState.storedTimeIntervalToDelete != null,
			title = "Delete",
			text = "Are you sure you want to delete the time interval \"${uiState.storedTimeIntervalToDelete?.name}\"?",
			confirmButtonText = "Delete",
			dismissButtonText = "Cancel",
			destructive = true,
			onConfirm = {
				uiState.storedTimeIntervalToDelete?.let {
					intervalListViewModel.deleteStoredTimeInterval(it)
				}
			},
			onDismissRequest = { intervalListViewModel.setStoredTimeIntervalToDelete(null) }
		)
		LazyColumn(
			modifier = modifier
				.fillMaxSize()
				.then(if (uiState.isLoading) Modifier.progressSemantics() else Modifier),
			verticalArrangement = Arrangement.spacedBy(16.dp),
			contentPadding = PaddingValues(16.dp)
		) {
			if (uiState.isLoading) {
				items(1) {
					StoredTimeIntervalCardSkeleton()
				}
				return@LazyColumn
			}
			items(
				items = uiState.storedTimeIntervals,
				key = { it.id }
			) { storedInterval ->
				StoredTimeIntervalCard(
					modifier = Modifier.animateItem(),
					storedTimeInterval = storedInterval,
					onStartTimer = onStartTimer,
					onDeleteAction = { intervalListViewModel.setStoredTimeIntervalToDelete(storedInterval) },
					onEditAction = { onEditTimeInterval(storedInterval.id) }
				)
			}
		}
	}
}

@Composable
private fun StoredTimeIntervalCard(
	modifier: Modifier = Modifier,
	storedTimeInterval: StoredTimeInterval,
	onStartTimer: (timeInterval: TimeInterval) -> Unit,
	onDeleteAction: () -> Unit,
	onEditAction: () -> Unit
) {
	Card(modifier = modifier) {
		Column(modifier = Modifier.padding(16.dp)) {
			Text(
				text = storedTimeInterval.name,
				style = MaterialTheme.typography.titleLarge,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis
			)
			Spacer(modifier = Modifier.height(16.dp))
			val timeInterval =
				TimeInterval(storedTimeInterval.workTime, storedTimeInterval.restTime, storedTimeInterval.intervals)
			HorizontalNameValuePair(
				name = "Intervals",
				value = timeInterval.intervals.toString()
			)
			HorizontalDivider()
			HorizontalNameValuePair(
				name = "Go duration",
				value = timeInterval.getDisplayWorkTime()
			)
			HorizontalDivider()
			HorizontalNameValuePair(
				name = "Pause duration",
				value = timeInterval.getDisplayRestTime()
			)
			Spacer(modifier = Modifier.height(16.dp))
			CardActionButtons(
				timeInterval = timeInterval,
				onStartTimer = onStartTimer,
				onDeleteAction = onDeleteAction,
				onEditAction = onEditAction
			)
		}
	}
}

@Composable
private fun StoredTimeIntervalCardSkeleton(modifier: Modifier = Modifier) {
	val placeholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
	val shimmerColors = listOf(placeholderColor, placeholderColor.copy(alpha = 0.24f), placeholderColor)
	val transition = rememberInfiniteTransition(label = "Skeleton shimmer")
	val shimmerProgress by transition.animateFloat(
		initialValue = 0f,
		targetValue = 1f,
		animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing)),
		label = "Highlight position"
	)
	val shimmer = Modifier
		.clip(CircleShape)
		.drawBehind {
			val bandWidth = size.width
			val startX = (size.width + bandWidth) * shimmerProgress - bandWidth
			drawRect(Brush.horizontalGradient(shimmerColors, startX = startX, endX = startX + bandWidth))
		}
	val typography = MaterialTheme.typography
	val titleHeight = with(LocalDensity.current) { typography.titleLarge.lineHeight.toDp() }
	val detailHeight = with(LocalDensity.current) { typography.bodyMedium.lineHeight.toDp() }

	Card(modifier = modifier.fillMaxWidth()) {
		Column(modifier = Modifier.padding(16.dp)) {
			Box(
				modifier = Modifier.height(titleHeight),
				contentAlignment = Alignment.CenterStart
			) {
				Box(
					Modifier
						.size(width = 168.dp, height = 16.dp)
						.then(shimmer)
				)
			}
			Spacer(modifier = Modifier.height(16.dp))
			val labelWidths = listOf(64.dp, 72.dp, 72.dp)
			labelWidths.forEachIndexed { index, labelWidth ->
				if (index > 0) HorizontalDivider()
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(detailHeight),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically
				) {
					Box(
						Modifier
							.size(labelWidth, 10.dp)
							.then(shimmer)
					)
					Box(
						Modifier
							.size(40.dp, 10.dp)
							.then(shimmer)
					)
				}
			}
			Spacer(modifier = Modifier.height(16.dp))
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.height(48.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				Box(
					Modifier
						.padding(horizontal = 4.dp)
						.size(40.dp)
						.then(shimmer)
				)
				Spacer(modifier = Modifier.width(8.dp))
				Box(
					Modifier
						.padding(horizontal = 4.dp)
						.size(40.dp)
						.then(shimmer)
				)
				Spacer(modifier = Modifier.weight(1f))
				Box(
					Modifier
						.size(112.dp, 40.dp)
						.then(shimmer)
				)
			}
		}
	}
}

@Composable
private fun CardActionButtons(
	modifier: Modifier = Modifier,
	timeInterval: TimeInterval,
	onStartTimer: (TimeInterval) -> Unit,
	onDeleteAction: () -> Unit,
	onEditAction: () -> Unit
) {
	Row(modifier = modifier) {
		AppIconButton(
			iconResourceId = R.drawable.ic_delete,
			contentDescription = "Delete",
			onClick = onDeleteAction
		)
		Spacer(modifier = Modifier.width(8.dp))
		AppIconButton(
			iconResourceId = R.drawable.ic_edit,
			contentDescription = "Edit",
			onClick = onEditAction
		)
		Spacer(
			modifier = Modifier
				.width(8.dp)
				.weight(1f)
		)
		LabelButton(
			text = "Start",
			iconResourceId = R.drawable.ic_play_arrow,
			onClick = { onStartTimer(timeInterval) }
		)
	}
}

@Composable
private fun HorizontalNameValuePair(
	modifier: Modifier = Modifier,
	name: String,
	value: String
) {
	Row(modifier = modifier) {
		Text(
			modifier = Modifier
				.weight(1f)
				.alpha(0.7f),
			text = name,
			style = MaterialTheme.typography.bodyMedium,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis
		)
		Spacer(modifier = Modifier.width(8.dp))
		Text(
			modifier = Modifier
				.weight(1f),
			text = value,
			style = MaterialTheme.typography.bodyMedium,
			maxLines = 1,
			textAlign = TextAlign.End
		)
	}
}

@PreviewFontScale
@PreviewScreenSizes
@Preview
@Composable
fun StoredTimeIntervalCardPreview() {
	AppTheme {
		Surface {
			val storedTimeInterval = StoredTimeInterval(
				name = "My Time Interval",
				workTime = 10000L,
				restTime = 5000L,
				intervals = 10
			)
			StoredTimeIntervalCard(
				modifier = Modifier.fillMaxWidth(),
				storedTimeInterval = storedTimeInterval,
				onStartTimer = {},
				onDeleteAction = {},
				onEditAction = {}
			)
		}
	}
}

@Preview
@Composable
private fun StoredTimeIntervalCardSkeletonPreview() {
	AppTheme {
		Surface {
			StoredTimeIntervalCardSkeleton(modifier = Modifier.padding(16.dp))
		}
	}
}
