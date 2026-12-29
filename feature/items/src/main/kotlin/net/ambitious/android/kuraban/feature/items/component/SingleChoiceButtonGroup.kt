package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * 選択肢から1つだけを選ぶボタンの並び。見た目は Material 3 の connected button group。
 *
 * @param options 先頭から順にボタンとして並べる。
 * @param onOptionSelect 押されたボタンの選択肢を渡す。選択中のボタンを押したときも呼ぶ。
 * @param optionContentDescription 読み上げに使う文言。表示の文字だけで通じるなら指定しない。
 */
@Composable
internal fun <T> SingleChoiceButtonGroup(
  options: List<T>,
  selectedOption: T,
  onOptionSelect: (T) -> Unit,
  optionLabel: @Composable (T) -> String,
  optionContentDescription: @Composable (T) -> String = optionLabel,
  optionColors: @Composable (T) -> ToggleButtonColors = { ToggleButtonDefaults.colors() },
) {
  Row(
    modifier = Modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
  ) {
    options.forEachIndexed { index, option ->
      ToggleButton(
        checked = option == selectedOption,
        onCheckedChange = { onOptionSelect(option) },
        // 両端と中間で形を変え、ひとつながりに見せる
        shapes = when (index) {
          0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
          options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
          else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
        colors = optionColors(option),
        modifier = Modifier.semantics { role = Role.RadioButton },
      ) {
        val description = optionContentDescription(option)
        Text(
          text = optionLabel(option),
          // 読み上げの文言は文字の側に付ける。ボタンの側に付けると表示の文字も続けて読まれる
          modifier = Modifier.semantics { contentDescription = description },
        )
      }
    }
  }
}
