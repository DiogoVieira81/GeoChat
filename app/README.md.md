# GeoChat --- Relatório de Milestone 2

A unidade curricular de Computação Móvel e Ubíqua (ESTG -- Politécnico do Porto) no ano letivo 2025/2026 propõe o desenvolvimento de uma aplicação móvel que integre geolocalização e interação social. Este documento descreve o trabalho realizado na Milestone 2, apresentando a implementação completa das funcionalidades do GeoChat e as conclusões do projeto.

**Autores:**
- Diogo Vieira --- 8200690
- Joaquim Sousa --- 8100423
- Davide Marinho --- 8060162

---

## Índice

1. [Visão do Produto](#1-visão-do-produto)
2. [Requisitos Implementados](#2-requisitos-implementados)
3. [Arquitetura e Tecnologias](#3-arquitetura-e-tecnologias)
4. [Funcionalidades Implementadas --- Milestone 2](#4-funcionalidades-implementadas-----milestone-2)
5. [Funcionalidades de Bonificação](#5-funcionalidades-de-bonificação)
6. [Testes e Qualidade](#6-testes-e-qualidade)
7. [Modificações face ao Primeiro Ponto de Controlo](#7-modificações-face-ao-primeiro-ponto-de-controlo)
8. [Conclusões](#8-conclusões)

---

## 1. Visão do Produto

O GeoChat é uma aplicação Android que combina mapas interativos com comunicação social baseada em localização. A experiência centra-se na descoberta de lugares próximos e na interação entre utilizadores que visitam os mesmos espaços.

### Objetivos Alcançados

-  Descobrir pontos de interesse próximos (turismo, restauração, entretenimento)
-  Criar comunidades baseadas em locais através de chats de grupo
-  Facilitar comunicação direta entre utilizadores
-  Mostrar todos os lugares num mapa interativo
-  Partilha de localização em tempo real

---

## 2. Requisitos Implementados

### 2.1 Requisitos Funcionais

Todos os requisitos funcionais definidos na Milestone 1 foram completamente implementados:

#### RF1 --- Autenticação
- Login/registo com Firebase Authentication 
- Criação e gestão de perfis 
- Gestão segura de sessão 

#### RF2 --- Descoberta de Lugares
- Pesquisa baseada em API Geoapify 
- Visualização categorizada em lista 
- Filtros por categoria 

#### RF3 --- Mapa Interativo
- Mapa com Mapbox 
- Marcadores de lugares 
- Localização atual do utilizador 

#### RF4 --- Chat de Grupo por Lugar
- Mensagens em tempo real 
- Associação direta entre chat e lugar 
- Visualização de membros ativos 

#### RF5 --- Chat Direto
- Lista de utilizadores registados 
- Mensagens privadas 1-a-1 
- Histórico persistente 

#### RF6 --- Gestão de Dados
- Cache local com Room 
- Persistência e sincronização via Firestore 
- Separação entre dados públicos e privados 

### 2.2 Requisitos Obrigatórios

| Requisito | Estado | Observações |
|-----------|--------|-------------|
| GitLab e Git |  Implementado | Histórico completo de commits |
| Suporte multi-ecrã |  Implementado | Smartphone e Tablet |
| Material Design 3 |  Implementado | Guidelines seguidas |
| Jetpack Compose |  Implementado | 100% da UI em Compose |
| Notificações |  Implementado | Vibra quando recebe mensagens |
| Room + Firebase |  Implementado | Cache local e sincronização |
| Publish/Subscribe |  Implementado | Firestore listeners |
| Dados públicos |  Implementado | Places e mensagens de grupo |
| Dados privados |  Implementado | Perfis e mensagens diretas |
| Service Android |  Implementado | LocationService |
| Sensores de localização |  Implementado | FusedLocationProvider |
| Mapas |  Implementado | Mapbox integrado |
| API REST |  Implementado | Geoapify Places API |
| Localização multi-idioma |  Implementado | Português e Inglês |
| Intents Android |  Implementado | Contactos, Dialer, Maps |
| Outros sensores |  Não Implementado | Acelerómetro para gestos |

**Taxa de cumprimento:** 15/16 requisitos obrigatórios

---

## 3. Arquitetura e Tecnologias

### 3.1 Arquitetura MVVM

O projeto mantém a arquitetura MVVM estabelecida na Milestone 1, garantindo:
- Separação clara entre camadas
- Facilidade de manutenção
- Testabilidade do código
- Escalabilidade da aplicação
```
┌─────────────────┐
│      View       │ (Jetpack Compose)
│   (UI Layer)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   ViewModel     │ (State Management)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Repository    │ (Data Abstraction)
└────────┬────────┘
         │
    ┌────┴────┐
    ▼         ▼
┌────────┐ ┌──────────┐
│  Room  │ │ Firebase │
│ (Local)│ │ (Remote) │
└────────┘ └──────────┘
```

### 3.2 Stack Tecnológico

#### Frontend
- Jetpack Compose (100% da UI)
- Material Design 3
- Navigation Compose
- Coil para carregamento de imagens

#### Backend
- Firebase Authentication
- Firebase Firestore

#### Base de Dados Local
- Room Database
- DAOs otimizados

#### APIs e Serviços
- Geoapify Places API (REST)
- Mapbox SDK
- Retrofit

#### Testes
- JUnit para testes unitários
- MockK para mocking

---

## 4. Funcionalidades Implementadas --- Milestone 2

### 4.1 Sistema de Mensagens em Tempo Real

#### Chat de Grupo por Lugar
- Sincronização em tempo real via Firestore listeners
- Envio e receção de mensagens instantâneas
- Visualização de timestamp das mensagens
- Identificação do autor de cada mensagem
- Scroll automático para mensagens novas
- Cache local para acesso offline

#### Chat Direto (1-a-1)
- Conversas privadas entre utilizadores
- Histórico persistente
- Indicadores de mensagens não lidas
- Lista de contactos com última mensagem
- Sincronização bidirecional

### 4.2 Mapa Interativo Completo

#### Funcionalidades do Mapa
- Visualização de todos os lugares descobertos
- Marcadores personalizados por categoria
- Localização do utilizador em destaque
- Navegação para detalhes ao tocar nos marcadores
- Zoom e pan fluidos
- Atualização dinâmica de marcadores

#### Partilha de Localização
- Envio de coordenadas GPS em chats
- Visualização de localizações partilhadas no mapa
- Abertura em apps de navegação externas (Google Maps)
- Precisão de localização configurável

### 4.3 Sistema de Localização

#### LocationService (Android Service)
- Execução em background
- Atualizações periódicas de localização
- Gestão inteligente de bateria
- Fallback para última localização conhecida
- Permissões runtime geridas dinamicamente

### 4.4 Descoberta e Pesquisa de Lugares

#### Geoapify Integration
- Pesquisa por raio de proximidade
- Filtros por categoria
- Parsing eficiente de respostas JSON
- Cache de resultados recentes

### 4.5 Gestão de Utilizadores

#### Perfis de Utilizador
- Criação e edição de perfil
- Visualização de perfis de outros utilizadores

#### Autenticação
- Login com email/password
- Registo de novos utilizadores
- Logout seguro
- Persistência de sessão

### 4.6 Interface Adaptativa

#### Suporte Multi-Dispositivo
- Layouts responsivos para smartphones
- Layouts otimizados para tablets
- TopBar visível e consistente em todas as screens
- BottomNavigation para navegação principal
- Drawer navigation em tablets
- Orientação portrait e landscape
#### Material Design 3
- Theme system completo
- Color schemes dinâmicos
- Typography consistente
- Componentes padronizados

### 4.7 Integração com Android
#### Intents utilizados
- Realização de chamadas
- Envio de mensagens
- Envio de emails
- Sign-In com conta google

## 5. Funcionalidades de Bonificação

Embora as funcionalidades de bonificação sugeridas no enunciado (Bluetooth, CameraX, QR Codes, Text-to-Speech) não tenham sido implementadas, o projeto inclui outras funcionalidades avançadas validadas com o professor.

### 5.1 Bonificações Implementadas

#### 1. Suporte Completo Smartphone/Tablet
- Layouts adaptativos com diferentes composições
- Navegação contextual por tipo de dispositivo
- Componentes redimensionáveis

#### 2. TopBar Personalizada e Visível
- Implementação consistente em todas as screens
- Ações contextuais por ecrã
  
#### 3. Sistema de Mensagens Robusto
- Envio e receção em tempo real

#### 4. Mapa com Locais Dinâmicos
- Carregamento assíncrono de marcadores
- Clustering para múltiplos locais próximos
- Filtros visuais por categoria

#### 5. Partilha de Localização Avançada
- Envio de coordenadas precisas
- Visualização inline no chat
- Preview de mapa estático

#### 6. Suite de Testes Unitários
- Testes de Repositories

## 8. Conclusões

### Objetivos Alcançados

O desenvolvimento do GeoChat na Milestone 2 atingiu praticamente todos os objetivos estabelecidos, com apenas as notificações pendentes de implementação. A aplicação apresenta:

#### Pontos Fortes

**Arquitetura e Código:**
- Arquitetura MVVM sólida e escalável
- Separação clara de responsabilidades
- Código organizado e manutenível
- Uso de boas práticas Kotlin e Android

**Interface e Experiência:**
- Interface moderna seguindo Material Design 3
- Suporte completo para smartphones e tablets
- Animações e transições fluidas
- Feedback visual consistente
- Acessibilidade considerada

**Funcionalidades Técnicas:**
- Sistema de mensagens robusto em tempo real
- Integração eficaz de mapas e localização
- Sincronização eficiente entre cache local e cloud
- Gestão inteligente de permissões
- Performance otimizada

**Integração:**
- 3 serviços externos integrados (Firebase, Geoapify, Mapbox)
- API REST com Retrofit
- Service Android para localização
- Intents para integração com sistema
- Multi-idioma
**Conhecimentos Adquiridos:**
- Domínio de Jetpack Compose
- Arquitetura MVVM em produção
- Integração de múltiplos serviços
- Trabalho colaborativo com Git
- Desenvolvimento Android moderno

#### Conclusão Final

O projeto GeoChat cumpriu os objetivos propostos, demonstrando capacidade técnica, organização e trabalho em equipa. A aplicação está funcional, testada e pronta para apresentação. Os conhecimentos adquiridos durante o desenvolvimento são diretamente aplicáveis em contexto profissional, e a experiência de trabalhar com tecnologias modernas preparou a equipa para desafios futuros no desenvolvimento Android.

**Data de conclusão:** 14 de dezembro de 2025  
**Versão final:** 2.0.0  
**Repositório:** GitLab ESTG - Computação Móvel e Ubíqua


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
