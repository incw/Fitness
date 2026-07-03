# Fitness

Тестовое Android для просмотра, поиска и фильтрации тренировок

## Возможности

- загрузка списка тренировок из API
- поиск по названию
- фильтрация по одному типу тренировки
- состояния loading, error и empty
- экран с информацией о тренировке;
- воспроизведение
- перемотка, изменение скорости и полноэкранный режим
- кэширование видео

## Ограничение источника видео

API возвращает один MP4-файл без альтернативных видеодорожек и без HLS/DASH

## Архитектура
- `api` — Retrofit-интерфейсы;
- `data` — DTO, мапперы и реализации репозиториев;
- `domain` — модели и контракты репозиториев;
- `presentation` — Fragment, ViewModel, UI state и адаптеры;
- `di` — Hilt-модули.
- 
## Технологии

- Kotlin;
- Android Views и XML
- ViewBinding
- RecyclerView и ListAdapter;
- Kotlin Coroutines и StateFlow
- Retrofit и Gson
- Hilt;
- AndroidX Media3 ExoPlayer