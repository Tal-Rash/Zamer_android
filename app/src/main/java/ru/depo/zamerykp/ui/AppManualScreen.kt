package ru.depo.zamerykp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Раздел встроенной инструкции пользователя.
 */
private data class ManualSection(
    val title: String,
    val items: List<String>,
)

// Полный текст инструкции, структурированный по основным функциям приложения
private val appManualSections = listOf(
    ManualSection(
        title = "1. Навигация по вкладкам",
        items = listOf(
            "«Локо» (иконка поезда) — список локомотивов, просмотр сведений с сервера (срок службы, даты ремонтов) и добавление новых локомотивов.",
            "Цветовая подсветка плиток: жёлтая — приближается срок очередного замера КП, красная — замер просрочен.",
            "«Архив» (иконка архива) — история всех выполненных замеров по каждому локомотиву.",
            "«Замер» (иконка колёсной пары в центре) — проведение нового замера КП вручную или с помощью голосового ввода.",
            "«Обмен» (иконка «Поделиться») — онлайн-синхронизация с веб-сервером, очередь неотправленных замеров, экспорт/импорт JSON и QR-код.",
            "«Настройки» (иконка шестерёнки) — параметры экрана и батареи, резервное копирование базы и эта инструкция."
        )
    ),
    ManualSection(
        title = "2. Проведение замера КП",
        items = listOf(
            "Откройте центральную вкладку «Замер», выберите серию (ТЭМ или ПЭ-2М), номер локомотива, дату и вид ремонта.",
            "Для каждой колёсной пары (левая и правая стороны) введите 4 параметра: Гребень (толщина гребня), Прокат, Крутизна, Бандаж (толщина бандажа).",
            "Промежуточный ввод автоматически сохраняется в черновик — можно прерваться и продолжить позже.",
            "После заполнения всех колёсных пар нажмите «Завершить замер» — запись попадёт в архив и в очередь отправки на сервер."
        )
    ),
    ManualSection(
        title = "3. Голосовой ввод (работает офлайн)",
        items = listOf(
            "Голосовое распознавание работает полностью без интернета на самом телефоне.",
            "Выбор стороны и пары: «первая левая», «вторая правая» или кратко «1 эл», «2 пэ».",
            "Ввод сразу 4 значений текущей стороны (по порядку: гребень, прокат, крутизна, бандаж): например, «28 3 и 5 9 65» или «1 левая 28 3 и 5 9 65».",
            "Ввод одного или нескольких параметров по названию (в любом порядке): «гребень 28», «прокат 3 и 5», «гребень 28 прокат 3», «крутизна 9 бандаж 65».",
            "Дробные числа диктуйте через «и» или «целых» (например, «3 и 5» запишется как 3.5).",
            "Управление: «дальше» / «следующая» — переход к следующей стороне; «замеры окончены» / «закончить замер» — завершение; «сохранить», «почта», «блютуз» — экспорт."
        )
    ),
    ManualSection(
        title = "4. Архив и просмотр таблиц",
        items = listOf(
            "Выберите локомотив во вкладке «Архив», чтобы открыть все его замеры в виде таблиц.",
            "В верхней части экрана замеров можно переключить порядок: «Сначала новые» или «Сначала старые».",
            "В вертикальной ориентации таблицу можно приближать и перемещать двумя пальцами (щипком).",
            "Двойное нажатие по экрану архива скрывает или возвращает нижнюю панель навигации для удобного просмотра.",
            "Кнопка «Поделиться» в шапке конкретного замера позволяет выгрузить его в файл JSON."
        )
    ),
    ManualSection(
        title = "5. Онлайн-синхронизация и обмен",
        items = listOf(
            "Во вкладке «Обмен» укажите «Адрес сервера» (HTTP) и «Пароль веб-входа» (кнопка «глазок» справа позволяет проверить введённый пароль).",
            "Нажмите «Синхронизировать» — приложение отправит завершённые локальные замеры на сервер и обновит архив и сведения по локомотивам.",
            "Если на сервере и в телефоне обнаружены разные версии локомотивов, приложение покажет окно выбора: оставить серверные данные или отправить локальные.",
            "При отсутствии связи можно обмениваться замерами через JSON-файл или QR-код."
        )
    ),
    ManualSection(
        title = "6. Настройки, батарея и резервная копия",
        items = listOf(
            "Включите «Не выключать экран», чтобы телефон не гас во время осмотра и замеров.",
            "Откройте «Настройки батареи» и отключите оптимизацию энергопотребления для приложения — это предотвратит остановку голосового ввода в фоне.",
            "Регулярно делайте «Создать резервную копию» (файл JSON), чтобы при смене телефона или переустановке можно было вернуть все данные кнопкой «Восстановить из резервной копии»."
        )
    )
)

/**
 * Экран встроенной инструкции пользователя, открываемый из Настроек.
 */
@Composable
fun AppManualScreen(
    padding: PaddingValues,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Инструкция к программе",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(appManualSections) { section ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        section.items.forEach { bullet ->
                            Text(
                                text = "• $bullet",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                    onClick = onBack
                ) {
                    Text("Назад в настройки")
                }
            }
        }
    }
}
