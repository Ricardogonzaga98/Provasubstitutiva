# Meus Remédios — Controle de Medicamentos

Aplicativo Android (Kotlin) desenvolvido como projeto avaliativo substitutivo.
Ajuda o usuário — especialmente idosos — a controlar seus medicamentos:
cadastro, horários, dosagens e marcação de "já tomei".

O código do app fica na pasta [`ControleMedicamentos/`](ControleMedicamentos),
que contém o projeto Android completo (Gradle + Kotlin).

## Funcionalidades

- ✅ Cadastro de medicamentos (nome, dosagem e horário)
- ✅ Lista de medicamentos com nome, dosagem e horário
- ✅ Editar e excluir medicamento (com confirmação antes de excluir)
- ✅ Marcar medicamento como "Tomado" (checkbox), com status por dia
- ✅ Persistência local de dados com **Room (SQLite)** — os dados continuam
  disponíveis mesmo após fechar o app
- ✅ Interface pensada para idosos: fontes grandes, botões grandes,
  alto contraste e navegação simples

## Tecnologia

- **Kotlin** + Android Studio
- **Room** para persistência local
- **ViewBinding** (sem findViewById)
- **Kotlin Coroutines + Flow** para atualização automática da lista
- **Material Components** para os componentes visuais

## Como abrir no Android Studio

1. Abra o Android Studio
2. **File > Open** e selecione a pasta `ControleMedicamentos`
3. Aguarde o Gradle sincronizar
4. Rode o app em um emulador ou dispositivo físico (botão ▶ "Run")

Requisitos mínimos: Android 7.0 (API 24) ou superior.

## Autor

Projeto desenvolvido para a disciplina de Desenvolvimento Mobile —
Faculdade Cesumar de Londrina (Unicesumar).