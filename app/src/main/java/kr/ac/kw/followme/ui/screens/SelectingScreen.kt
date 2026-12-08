package kr.ac.kw.followme.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.sampleDestinations
import kr.ac.kw.followme.data.toFloorLabel
import kr.ac.kw.followme.ui.components.PlaceVisual
import kr.ac.kw.followme.ui.components.photo
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.theme.FollowMeTheme

/**
 * 2. 목적지 선택·검색 화면.
 *
 * 검색어와 층 선택은 안내 로직과 무관한 화면 내부 상태라서 GuideState 로 올리지 않고
 * 여기서만 들고 있는다. (화면 전환은 GuideState 만 보고 결정한다)
 */
@Composable
fun SelectingScreen(
    destinations: List<Destination>,
    onSelect: (Destination) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFloor by rememberSaveable { mutableStateOf<Int?>(null) }
    val floors = remember(destinations) { destinations.mapNotNull { it.floor }.distinct().sorted() }
    val filtered = remember(destinations, query, selectedFloor) {
        val terms = query.trim().replace(Regex("지하\\s+(?=\\d+층)"), "지하").split(Regex("\\s+"))
        destinations.filter { dest ->
            val label = listOfNotNull(dest.building, dest.displayName, dest.category, dest.photo?.caption).joinToString(" ")
            val floor = dest.floor?.toFloorLabel()?.replace(" ", "").orEmpty()
            (selectedFloor == null || selectedFloor == dest.floor) &&
                terms.all { term ->
                    label.contains(term, ignoreCase = true) ||
                        if (term.endsWith("층") && term != "층") floor == term else floor.contains(term)
                }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 28.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("목적지 선택", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
            SearchBox(query, onQueryChange = { query = it }, modifier = Modifier.weight(1.2f))
            SecondaryButton(text = "취소", icon = Icons.Rounded.Close, onClick = onCancel)
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { CategoryChip("전체", selectedFloor == null) { selectedFloor = null } }
            items(floors, key = { it }) { floor ->
                CategoryChip(floor.toFloorLabel(), floor == selectedFloor) { selectedFloor = floor }
            }
        }
        if (filtered.isEmpty()) {
            EmptyResult(query)
        } else {
            val (rooms, facilities) = filtered.partition { it.category == "강의실" }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 235.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                if (facilities.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(facilities, key = { it.id }) { dest ->
                                Surface(onClick = { onSelect(dest) }, shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                                    Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(MaterialTheme.shapes.small)) {
                                            PlaceVisual(dest, Modifier.fillMaxSize())
                                        }
                                        Text(dest.displayName, Modifier.padding(horizontal = 12.dp),
                                            style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                            }
                        }
                    }
                }
                if (rooms.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("강의실 ${rooms.size}", style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp))
                    }
                }
                items(rooms, key = { it.id }) { dest ->
                    DestinationCard(dest = dest, onClick = { onSelect(dest) })
                }
            }
        }
    }
}

@Composable
private fun SearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        textStyle = MaterialTheme.typography.bodyMedium,
        placeholder = {
            Text("호실 또는 장소 이름 검색", style = MaterialTheme.typography.bodyMedium)
        },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(24.dp))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "검색어 지우기",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    )
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, colors.outline),
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun DestinationCard(
    dest: Destination,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            PlaceVisual(dest, Modifier.fillMaxWidth().height(112.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(dest.displayName, style = MaterialTheme.typography.headlineSmall)
                    Text(dest.photo?.caption ?: dest.category, style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant)
                }
                dest.floor?.let {
                    Text(it.toFloorLabel(), style = MaterialTheme.typography.labelSmall, color = colors.primary)
                }
            }
        }
    }
}

@Composable
private fun EmptyResult(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(96.dp),
            )
            Text(
                text = if (query.isBlank()) "표시할 목적지가 없습니다" else "'$query' 검색 결과가 없습니다",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .width(640.dp),
            )
        }
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun SelectingScreenPreview() {
    FollowMeTheme {
        SelectingScreen(destinations = sampleDestinations, onSelect = {}, onCancel = {})
    }
}
