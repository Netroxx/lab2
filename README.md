# 🚗 AutoFlow — Sistema de Aluguel de Carros (Laboratório 2)

## 📌 Sobre o Projeto
O **AutoFlow** é um sistema web completo para **gestão de aluguel de automóveis com análise financeira e contratos de crédito**, desenvolvido em **Java 17 + Spring Boot (MVC, Data JPA, Security, Thymeleaf)**.

O projeto evoluiu a modelagem inicial do Laboratório 2 para uma aplicação funcional completa, com novas interfaces modernas (modo claro/escuro), fluxo completo de pedidos e contratos, simulação de crédito bancário em tempo real, painel analítico e API REST.

---

## ✨ Funcionalidades e Novos Requisitos Implementados

### 👤 Clientes
- **Cadastro e Autenticação** segura com Spring Security + BCrypt (`/cadastro`, `/login`)
- **Catálogo Inteligente de Frota** com filtros por marca/modelo/placa, categoria, disponibilidade e preço máximo (`/`)
- **Simulador em Tempo Real** de diárias, seguro total (+R$ 35/dia) e financiamento bancário (Tabela Price) (`/automoveis/{id}`, `/pedidos/novo`)
- **Gestão Completa de Pedidos**: criar, consultar status com stepper visual, modificar datas/condições, cancelar e acompanhar linha do tempo de auditoria (`/pedidos`)
- **Perfil & Rendimentos (até 3 fontes)**: cadastro de empregadores e rendas com cálculo automático de **Score de Crédito (350–950)** e faixa de risco (`/perfil`)
- **Contratos Digitais**: visualização formatada para impressão/PDF e **assinatura digital com 1 clique** (`/contratos`)
- **Avaliações de Veículos**: sistema de notas (1 a 5 estrelas) e comentários por clientes

### 🏦 Agentes (Empresas Locadoras e Bancos)
- **Mesa de Avaliação Financeira (`/agente/avaliacoes`)**:
  - Visualização das fontes de rendimento do cliente, score de crédito e **barra de comprometimento de renda (%)**
  - Colocar pedidos **Em Análise**, **Aprovar & Emitir Contrato** (com taxa de juros e parcelamento customizáveis) ou **Rejeitar** com parecer registrado
  - Encerrar locações ativas devolvendo o veículo à frota disponível
- **Gestão de Frota (CRUD de Automóveis)** (`/frota`): cadastrar, editar dados/tarifas e pausar/ativar disponibilidade
- **Dashboard Analítico (`/dashboard`)**: KPIs em tempo real e gráficos interativos (Chart.js) de pedidos por status e frota por categoria

### 🔌 API REST
- `GET /api/automoveis` — Lista completa da frota em JSON
- `GET /api/simular` — Simulação de locação e crédito via query params
- `GET /api/dashboard/stats` — Estatísticas agregadas para gráficos

---

## 🔐 Contas de Demonstração (Pré-carregadas)
Ao iniciar o sistema, o `DataSeeder` popula automaticamente 8 veículos, pedidos de exemplo, contratos, avaliações e 3 contas prontas (também acessíveis com 1 clique na tela de login):

| Perfil | E-mail | Senha |
| --- | --- | --- |
| 👤 Cliente (Lucas Almeida) | `cliente@autoflow.com` | `123456` |
| 🏦 Agente Bancário (Banco CredAuto) | `banco@autoflow.com` | `123456` |
| 🏢 Agente Empresa (AutoFlow Locadora) | `empresa@autoflow.com` | `123456` |

---

## 🚀 Como Executar

### Modo Desenvolvimento (H2 em memória — pronto para uso imediato)
```bash
./mvnw spring-boot:run
```
Acesse em: **http://localhost:8080**  
Console H2 disponível em: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:alugueldb`, usuário `sa`, senha vazia).

### Modo Produção (PostgreSQL)
Configure as variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` e execute:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### Executar Testes Automatizados
```bash
./mvnw test
```

---

## 📊 Diagramas
Os diagramas originais do projeto estão disponíveis na pasta `docs`:
- `docs/CasosUso.pdf`
- `docs/DiagramaPacotes.pdf`
- `docs/DiagramaUML.pdf`
- `docs/Personas.pdf`
