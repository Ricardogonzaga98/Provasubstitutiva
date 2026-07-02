# Meus Remédios — Controle de Medicamentos

Aplicativo Android (Kotlin) desenvolvido como projeto avaliativo substitutivo.
Ajuda o usuário — especialmente idosos — a controlar seus medicamentos:
cadastro, horários, dosagens e marcação de "já tomei".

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

## Arquitetura do projeto

```
app/src/main/java/com/cesumar/controlemedicamentos/
├── MainActivity.kt          # Tela inicial: lista de medicamentos
├── CadastroActivity.kt      # Tela de cadastro/edição
├── MedicamentoAdapter.kt    # Adapter do RecyclerView
└── data/
    ├── Medicamento.kt       # Entidade (tabela) do Room
    ├── MedicamentoDao.kt    # Operações de banco (insert/update/delete/listar)
    └── AppDatabase.kt       # Configuração do banco Room (singleton)
```

## Como abrir no Android Studio

1. Abra o Android Studio
2. **File > Open** e selecione a pasta `ControleMedicamentos`
3. Aguarde o Gradle sincronizar (o Android Studio baixa automaticamente
   o Gradle Wrapper na primeira sincronização, caso ainda não esteja
   presente)
4. Rode o app em um emulador ou dispositivo físico (botão ▶ "Run")

Requisitos mínimos: Android 7.0 (API 24) ou superior.

## Como funciona a persistência

Os dados são salvos em um banco de dados SQLite local, gerenciado pela
biblioteca **Room**. Cada medicamento é uma linha na tabela `medicamentos`,
com os campos `nome`, `dosagem`, `horario` e `tomado`. Como a leitura da
lista é feita com `Flow`, a tela é atualizada automaticamente sempre que
um medicamento é criado, editado, excluído ou marcado como tomado — sem
necessidade de recarregar a tela manualmente.

O status "tomado" é reiniciado automaticamente a cada novo dia, para que
o usuário possa marcar novamente o remédio como tomado no dia seguinte.

## Decisões de design (público idoso)

- Textos com tamanho mínimo de 16sp, títulos com 22–28sp
- Botões grandes (altura mínima de 52–60dp) para facilitar o toque
- Alto contraste entre texto e fundo (azul escuro sobre branco)
- Checkbox grande e destacado para marcar "Já tomei"
- Confirmação antes de excluir, evitando exclusões acidentais
- Navegação simples: apenas duas telas (lista e cadastro/edição)

## Autor

Projeto desenvolvido para a disciplina de Desenvolvimento Mobile —
Faculdade Cesumar de Londrina (Unicesumar).
