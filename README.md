# Desenvolvimento do Laboratório 2 - Sistema de Aluguel

# 🚗 Sistema de Aluguel de Carros

## 📌 Sobre o Projeto
Este projeto tem como objetivo o desenvolvimento de um **sistema web para gestão de aluguel de automóveis**, permitindo que usuários realizem, modifiquem, consultem e cancelem pedidos de aluguel de forma online.

O sistema também permite que **agentes (empresas e bancos)** avaliem e aprovem os pedidos com base em critérios financeiros.

---

## 🎯 Objetivos
- Desenvolver um sistema seguindo **arquitetura MVC**
- Implementar funcionalidades principais de aluguel de veículos
- Garantir alinhamento entre **modelagem UML e código**
- Criar um sistema funcional com base nos requisitos levantados

---

## 🧠 Requisitos do Sistema

### 👤 Usuários (Clientes)
- Cadastro no sistema
- Criar pedidos de aluguel
- Consultar pedidos
- Modificar pedidos
- Cancelar pedidos

### 🏢 Agentes (Empresas/Bancos)
- Avaliar pedidos
- Modificar pedidos
- Aprovar ou rejeitar contratos

---

## 🚘 Dados Gerenciados

### 👤 Cliente
- Nome  
- CPF  
- RG  
- Endereço  
- Profissão  
- Empregador(es)  
- Renda (até 3 fontes)  

### 🚗 Automóvel
- Matrícula  
- Ano  
- Marca  
- Modelo  
- Placa  

### 📄 Contrato
- Pode estar vinculado a um **contrato de crédito**
- Pode envolver:
  - Cliente  
  - Empresa  
  - Banco  

---

## 🏗️ Arquitetura

O sistema segue o padrão:

- **MVC (Model - View - Controller)**
- Aplicação Web em **Java (Spring Boot)**

Divisão em subsistemas:
- Gestão de pedidos e contratos
- Geração dinâmica de páginas web

---

## 🔄 Processo de Desenvolvimento

### 🧩 Sprint 01
- Diagrama de Casos de Uso  
- Histórias de Usuário  
- Diagrama de Classes  
- Diagrama de Pacotes  

### 🔧 Sprint 02
- Revisão dos diagramas  
- Diagrama de Componentes  
- CRUD de Cliente (Java + MVC)  

### 🚀 Sprint 03
- Revisão final dos diagramas  
- Diagrama de Implantação  
- Protótipo funcional:
  - Criar pedido  
  - Consultar status do pedido  

---

## 📂 Estrutura de Pastas
.
├── docs/ # 📁 Documentação do projeto
│ ├── CasosUso.pdf
│ ├── DiagramaPacotes.pdf
│ ├── DiagramaUML.pdf
│ ├── Personas.pdf
│
├── src/ # 💻 Código fonte
│
├── README.md # 📄 Documentação principal
.



---

## 📊 Diagramas

Os diagramas do projeto estão disponíveis na pasta `docs`:

- 📌 **Casos de Uso** → `docs/CasosUso.pdf`
- 📦 **Diagrama de Pacotes** → `docs/DiagramaPacotes.pdf`
- 🧱 **Diagrama UML (Classes)** → `docs/DiagramaUML.pdf`
- 👥 **Personas** → `docs/Personas.pdf`

---

## ✅ Critérios de Avaliação

- Qualidade do sistema produzido  
- Aderência aos requisitos  
- Alinhamento entre UML e implementação  
- Evolução dos modelos ao longo das sprints  

---

## ⚙️ Tecnologias Utilizadas

- Java  
- Spring Boot  
- Spring MVC    
- Git / GitHub  

---

## 🚀 Como Executar o Projeto

### Maven
```bash
git clone <url-do-repositorio>
cd projeto
./mvnw spring-boot:run
