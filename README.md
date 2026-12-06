# Cubix

Jogo para Android feito em Java para a matéria de **Programação III** do curso de Sistemas de Informação da **UEMG – Unidade Passos**.

## Integrante

- Eduardo de Oliveira Santana

## Objetivo

Colocar em prática o que foi ensinado em aula criando um jogo para celular.
O jogo é inspirado no mapa *Block Dash*, do Stumble Guys, e usa recursos do próprio aparelho, como o sensor de movimento (acelerômetro), a tela de toque, o som e a vibração.

## Telas

<table>
  <tr>
    <td align="center"><img src="docs/prints/menu.jpg" width="200" alt="Menu inicial"><br>Menu</td>
    <td align="center"><img src="docs/prints/jogo.jpg" width="200" alt="Jogo rodando"><br>Jogo</td>
    <td align="center"><img src="docs/prints/game_over.jpg" width="200" alt="Fim de jogo"><br>Fim de jogo</td>
    <td align="center"><img src="docs/prints/ranking.jpg" width="200" alt="Ranking"><br>Ranking</td>
  </tr>
</table>

## Como funciona o jogo

- Você controla uma **bola** em uma pista com 5 colunas.
- Blocos vêm descendo pela tela, como se o chão estivesse andando.
- **Incline o celular** para mover a bola para os lados, para frente e para trás.
- **Toque na tela** para a bola pular os blocos baixos.
- Encostar num bloco não mata, mas ele **empurra** a bola. Se a bola for empurrada para fora da pista, ela **cai** e o jogo acaba.
- Você só tem **1 vida**.

### Fases

| Fase | Para passar | O que muda |
|---|---|---|
| 1ª | 10 waves | Só blocos altos |
| 2ª | 15 waves | Entram os blocos baixos (tem que pular) |
| 3ª | 25 waves | Duas fileiras seguidas e menos espaço |
| Depois | waves infinitas | A velocidade continua aumentando, mas aos poucos (até 2 vezes a da 1ª fase) |

## Funcionalidades

- Controle da bola inclinando o celular (acelerômetro)
- Pulo tocando na tela
- Blocos gerados de forma aleatória, a partir de 25 padrões prontos (que também podem vir espelhados)
- Fases que ficam mais rápidas e mais difíceis, com a bola acelerando junto para sempre dar tempo de desviar
- Pontuação: 1 ponto por wave e 1 ponto extra por bloco pulado
- Sons (pulo, batida, ponto, fase nova e queda) e vibração quando a bola bate num bloco ou cai
- Jogo em tela cheia
- Tela de fim de jogo com pontos, fase alcançada e aviso de novo recorde
- Ranking dos 10 melhores salvo no celular (banco de dados SQLite), com o nome do jogador
- Excluir um recorde do ranking tocando e segurando nele

## Recursos da aula utilizados

| Recurso | Onde está no jogo |
|---|---|
| Activities, layouts XML e `findViewById` | Telas de menu, jogo, fim de jogo e ranking |
| Intent explícita e `putExtra` | O jogo manda os pontos e a fase para a tela de fim de jogo |
| `SurfaceView`, `SurfaceHolder` e thread (game loop) | `GameView`: o jogo é desenhado numa thread separada |
| `Canvas` e `Paint` | Desenho da pista, dos blocos, da bola e do placar |
| Animação quadro a quadro | Tudo se move de acordo com o tempo entre um quadro e outro |
| `runOnUiThread` | A thread do jogo avisa a tela quando a bola cai |
| Acelerômetro (`SensorManager`) | Inclinar o celular move a bola (liga no `onResume`, desliga no `onPause`) |
| Toque na tela (`onTouchEvent`) | Pular |
| Sons (`SoundPool`) | Efeitos sonoros do jogo |
| Vibração (`Vibrator`) | Ao bater num bloco e ao cair |
| Modo imersivo | Tela cheia durante o jogo |
| SQLite (`SQLiteOpenHelper`, DAO e Model) | Ranking dos recordes: salvar, listar e excluir |
| `ListView` e menu de contexto | Tela do ranking |

## Como executar

### O que você precisa

- **Android Studio** instalado
- Um **celular Android** (versão 6.0 ou mais nova) ou o **emulador** do Android Studio

### Passo a passo

1. Baixe o projeto: use o botão **Code → Download ZIP** aqui no GitHub e descompacte, ou clone com `git clone`.
2. No Android Studio, clique em **File → Open** e escolha a pasta `Cubix`.
3. Espere o Android Studio terminar de preparar o projeto (barra de carregamento embaixo da janela).
4. Escolha onde o jogo vai rodar, na lista ao lado do botão ▶:
   - **No celular:** ligue a *Depuração USB* (explicado abaixo) e conecte o celular no computador pelo cabo.
   - **No emulador:** escolha um celular virtual.
5. Clique no botão **▶ Run**.

### Como ligar a depuração USB

A depuração USB deixa o computador instalar o jogo no celular pelo cabo.

1. No celular, vá em **Configurações → Sobre o telefone** e toque **7 vezes** em **Número da versão**.
2. Volte e entre em **Configurações → Sistema → Opções do desenvolvedor**.
3. Ligue a **Depuração USB**.
4. Quando conectar o cabo, aceite a mensagem que aparece no celular.

> Os nomes dos menus podem mudar um pouco dependendo da marca do celular.

### Rodando no emulador

Para o jogo não travar e o teclado funcionar direito, abra o emulador em uma janela separada (e não dentro do Android Studio):

1. No Android Studio, vá em **File → Settings → Tools → Emulator**.
2. Desmarque a opção **Launch in the Running Devices tool window**.
3. Clique em **OK**, feche o emulador (se estiver aberto) e clique em **▶ Run** de novo.

### Controles

**Celular**
- Mover a bola: Inclinar o celular
- Pular: Tocar na tela

**Computador**
- Mover a bola: Setas do teclado (← → ↑ ↓)
- Pular: Apertar a barra de espaço