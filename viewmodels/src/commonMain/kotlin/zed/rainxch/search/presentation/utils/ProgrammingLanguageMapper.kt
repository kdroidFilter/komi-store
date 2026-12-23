package zed.rainxch.search.presentation.utils
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.search.presentation.model.ProgrammingLanguageUi
import zed.rainxch.search.presentation.model.ProgrammingLanguageUi.*

fun ProgrammingLanguageUi.label(): TextKey =
    when (this) {
        All -> Texts.language_all
        Kotlin -> Texts.language_kotlin
        Java -> Texts.language_java
        JavaScript -> Texts.language_javascript
        TypeScript -> Texts.language_typescript
        Python -> Texts.language_python
        Swift -> Texts.language_swift
        Rust -> Texts.language_rust
        Go -> Texts.language_go
        CSharp -> Texts.language_csharp
        CPlusPlus -> Texts.language_cpp
        C -> Texts.language_c
        Dart -> Texts.language_dart
        Ruby -> Texts.language_ruby
        PHP -> Texts.language_php
    }
