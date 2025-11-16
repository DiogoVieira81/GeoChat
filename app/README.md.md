# GeoChat --- Relatório de Milestone 1

A unidade curricular de **Computação Móvel e Ubíqua** (ESTG --
Politécnico do Porto) no ano letivo **2025/2026** propõe o
desenvolvimento de uma aplicação móvel que integre geolocalização e
interação social. Este documento descreve o trabalho realizado na
**Milestone 1**, bem como as funcionalidades já antecipadas para a
entrega seguinte.

**Autores:** 
- Diogo Vieira --- 8200690
- Joaquim Sousa --- 8100423
- Davide Marinho --- 8060162

------------------------------------------------------------------------

## Índice

1.  Visão do Produto
2.  Análise do Problema
3.  Requisitos do Programa
4.  Estratégia de Implementação
5.  Funcionalidades Implementadas --- Milestone 1
6.  Funcionalidades Extra
7.  Arquitetura e Tecnologias
8.  Mockups e Pré-visualizações
9.  Conclusões

------------------------------------------------------------------------

## 1. Visão do Produto

O **GeoChat** é uma aplicação Android que combina mapas interativos com
comunicação social baseada em localização. A experiência centra-se na
descoberta de lugares próximos e na interação entre utilizadores que
visitam os mesmos espaços.

### Objetivos principais

-   Descobrir pontos de interesse próximos (turismo, restauração,
    entretenimento). 
-   Criar comunidades baseadas em locais através de chats de grupo. 
-   Facilitar comunicação direta entre utilizadores. 
-   Mostrar todos os lugares num mapa interativo.

------------------------------------------------------------------------

## 2. Análise do Problema

A aplicação surge da observação de que existem apps especializadas em
**descoberta de locais** e outras focadas em **comunicação**, mas poucas
conseguem unir ambos os mundos numa experiência coerente.

### Público-alvo

-   Turistas que procuram locais de interesse nas proximidades.
-   Residentes interessados em explorar a sua cidade.
-   Pessoas que desejam interagir em contexto de eventos ou espaços
    específicos.

O problema central pode ser resumido em três questões: - Como descobrir
lugares interessantes nas proximidades?
- Como comunicar com outros utilizadores sobre esses lugares?
- Como facilitar recomendações e partilhas em tempo real?

------------------------------------------------------------------------

## 3. Requisitos do Programa

Os requisitos estruturam o funcionamento previsto do GeoChat e
dividem-se entre **funcionais** e **não funcionais**.

### Requisitos Funcionais

-   **RF1 --- Autenticação**
    -   Login/registo com Firebase Authentication
    -   Criação e gestão de perfis
    -   Gestão segura de sessão
-   **RF2 --- Descoberta de Lugares**
    -   Pesquisa baseada em API Geoapify
    -   Visualização categorizada em lista
    -   Filtros por categoria
-   **RF3 --- Mapa Interativo**
    -   Mapa com Mapbox
    -   Marcadores de lugares
    -   Localização atual do utilizador
-   **RF4 --- Chat de Grupo por Lugar**
    -   Mensagens em tempo real
    -   Associação direta entre chat e lugar
    -   Visualização de membros ativos
-   **RF5 --- Chat Direto**
    -   Lista de utilizadores registados
    -   Mensagens privadas 1-a-1
    -   Histórico persistente
-   **RF6 --- Gestão de Dados**
    -   Cache local com Room
    -   Persistência e sincronização via Firestore
    -   Separação entre dados públicos e privados

### Requisitos Não Funcionais

-   **Usabilidade**
    -   Interface intuitiva seguindo Material Design 3
    -   Suporte multi-ecrã
-   **Performance**
    -   Paginação
    -   Cache para reduzir chamadas externas
-   **Segurança**
    -   Autenticação segura
    -   Controlo de permissões de localização

------------------------------------------------------------------------

## 4. Estratégia de Implementação

A aplicação segue a arquitetura **MVVM**, garantindo separação clara
entre camadas, escalabilidade e facilidade na realização de testes.

------------------------------------------------------------------------

## 5. Funcionalidades Implementadas --- Milestone 1

Nesta fase foram concluídas todas as funcionalidades obrigatórias, desde
interface em **Jetpack Compose**, mockups e suporte multi-dispositivo
até ao fluxo de autenticação e estruturação da navegação.

------------------------------------------------------------------------

## 6. Funcionalidades Extra (Antecipação da Milestone 2)

Para além dos requisitos da Milestone 1, foram implementados componentes
avançados que preparam o sistema para a expansão futura.

### Base de Dados Online com Cache Local

-   Room (User, Place, Message, DirectMessage)
-   DAOs otimizados e TypeConverters
-   Firebase Firestore como fonte remota

### Integração com API REST

-   Geoapify Places API
-   Retrofit com logging e timeouts
-   Parsing com Gson

### Sensores de Localização

-   FusedLocationProviderClient
-   Gestão de permissões
-   Atualizações em tempo real (com fallback)

### Mapas e Marcadores

-   Mapbox integrado
-   Marcadores dinâmicos e personalizados
-   Localização do utilizador em destaque

### Padrão Repository

-   Abstração de data sources
-   Maior testabilidade e modularidade

### Navegação Multi-Screen

Foram implementadas as seguintes **8 screens**: - LoginScreen
- PlacesScreen
- PlaceChatScreen
- MembersScreen
- UsersListScreen 
- DirectChatScreen 
- ContactsScreen 
- ProfileScreen

------------------------------------------------------------------------

## 7. Conclusões

O desenvolvimento do **GeoChat** na Milestone 1 cumpriu integralmente os
requisitos, enquanto antecipou funcionalidades importantes da segunda
fase. O projeto apresenta uma base sólida que conjuga UI moderna,
sincronização em tempo real, gestão de dados híbrida e integração com
múltiplos serviços.

### Requisitos Cumpridos -- Milestone 1

-   Controlo de versões 
-   Suporte multi-dispositivo 
-   Material Design 3 
-   UI integral em Compose 
-   Mockups e componentes interativos

### Funcionalidades Antecipadas -- Milestone 2

-   Room completo 
-   Firestore 
-   API Geoapify 
-   Mapbox 
-   Localização em tempo real 
-   Navegação Compose multi-screen

### Lições aprendidas

-   MVVM + Repository demonstrou ser escalável 
-   Compose acelerou o desenvolvimento 
-   Firebase simplificou sincronização 
-   Room melhorou significativamente a performance 
-   Retrofit tornou a integração com APIs fluida
