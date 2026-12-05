# Cubix

Jogo para Android feito em Java para a matéria de **Programação III** do curso de Sistemas de Informação da **UEMG – Unidade Passos**.

## Integrante

- Eduardo de Oliveira Santana

## Objetivo

Colocar em prática o que foi ensinado em aula criando um jogo para celular.
O jogo é inspirado no mapa *Block Dash*, do Stumble Guys, e usa recursos do próprio aparelho, como o sensor de movimento (acelerômetro), a tela de toque, o som e a vibração.




## Como funciona o jogo

- Você controla uma **bola** em uma pista com 5 colunas.
- Blocos vêm descendo pela tela, como se o chão estivesse andando.
- **Incline o celular** para mover a bola para os lados, para frente e para trás.
- **Toque na tela** para a bola pular os blocos baixos.
- Encostar num bloco não mata, mas ele **empurra** a bola. Se a bola for empurrada para fora da pista, ela **cai** e o jogo acaba.
- Você só tem **1 vida**.

### Fases

| 1ª | 10 waves | Só blocos altos |
| 2ª | 15 waves | Entram os blocos baixos (tem que pular) |
| 3ª | 25 waves | Duas fileiras seguidas e menos espaço |
| Depois | waves infinitas | A velocidade aumenta a cada 25 waves |

## Funcionalidades

- Controle da bola inclinando o celular (acelerômetro)
- Pulo tocando na tela
- Blocos gerados de forma aleatória, a partir de padrões prontos
- Fases que ficam mais rápidas e mais difíceis
- Pontuação: 1 ponto por wave e 1 ponto extra por bloco pulado
- Sons e vibração quando a bola bate num bloco
- Jogo em tela cheia
- Tela de fim de jogo com pontos e fase alcançada
- Ranking dos recordes salvo no celular (banco de dados SQLite)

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

|Celular|   Mover a bola: Inclinar o celular
            Pular: Tocar na tela

|Computador|Mover a bola: Setas do teclado (← → ↑ ↓)
            Pular: Apertar a barra de espaço.