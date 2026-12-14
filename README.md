<div align="center">

# 🩺 UpFit — Apoio ao Autocuidado na Síndrome Metabólica

**Aplicativo móvel nativo Android que integra dados nutricionais científicos brasileiros (Tabela TACO), monitoramento clínico e gamificação sustentável.**

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-12%2B%20(API%2031)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://www.android.com/)
[![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL%20%26%20Auth-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)


</div>

---

## 📌 Sobre o Projeto

A **Síndrome Metabólica (SM)** afeta cerca de **38,4% da população adulta brasileira**, exigindo acompanhamento contínuo de indicadores clínicos e hábitos alimentares. Entretanto, pacientes frequentemente enfrentam a **fragmentação das ferramentas digitais de saúde**, precisando alternar entre aplicativos isolados para contagem calórica (muitas vezes baseados em tabelas estrangeiras ou colaborativas sem validação), alarmes de medicação e anotações manuais de exames.

O **UpFit** foi desenvolvido como Trabalho de Conclusão de Curso (TCC) em **Ciência da Computação na Universidade Federal do Ceará (UFC) — Campus de Quixadá** para centralizar essa jornada em uma plataforma acessível, gratuita e motivadora.

> ⚠️ **Aviso:** O UpFit tem caráter estritamente informativo e organizacional de apoio ao autocuidado, não substituindo diagnóstico médico, prescrição nutricional ou acompanhamento profissional.

---

## ✨ Principais Funcionalidades

* **🥗 Consulta Nutricional Oficial (Tabela TACO):** Busca entre os **597 alimentos brasileiros** da 4ª edição da Tabela Brasileira de Composição de Alimentos (NEPA/UNICAMP), com cálculo proporcional automático à gramatura informada:
  $$V_{\text{consumido}} = \frac{V_{100\text{g}} \times g}{100}$$
* **📊 Diário Alimentar e Saldo Energético:** Registro das cinco refeições diárias (*Café da manhã, Almoço, Lanche da tarde, Jantar e Ceia*) com cálculo dinâmico do orçamento calórico ($C_{\text{restante}} = M_{\text{cal}} - C_{\text{comida}} + C_{\text{exercício}}$) e distribuição de macronutrientes.
* **❤️ Monitoramento Clínico Integrado:** Acompanhamento histórico e gráfico de **peso, circunferência da cintura, glicemia, pressão arterial, sono e exercícios físicos**.
* **💊 Gestão de Medicamentos e Alarmes:** Cadastro de medicações e condições de saúde sincronizado com lembretes e alertas locais.
* **🎮 Gamificação Sustentável (Teoria do Flow & Autodeterminação):**
  * **Missões Diárias (XP):** Sorteio determinístico semanal adaptado aos perfis *Leve*, *Padrão* e *Intenso*.
  * **Sequências (Streaks) & Mecanismo *Respiro*:** Sistema de proteção de progresso (adquirido a cada 3 dias consecutivos, até o limite de 2 unidades) que evita a punição brusca por falhas isoladas e reduz a desmotivação.
  * **Mural de Conquistas:** 11 medalhas permanentes desbloqueadas por marcos reais de autocuidado.
* **🔐 Segurança e Privacidade (LGPD):** Autenticação via E-mail/Senha e Google Sign-In (OAuth 2.0) com isolamento de dados por usuário via **Row Level Security (RLS)** no PostgreSQL.

---

## 🏗️ Arquitetura e Tecnologias

O aplicativo segue a arquitetura **MVVM (Model-View-ViewModel)** aliada ao padrão de repositório centralizado:

* **Linguagem & UI:** Kotlin + Jetpack Compose (Material 3, temas Claro e Escuro).
* **Assincronicidade:** Kotlin Coroutines & `StateFlow`.
* **Backend as a Service (BaaS):** Supabase (Auth + PostgreSQL com políticas RLS em 12 tabelas relacionais).
* **Base Nutricional:** Integração com os dados estruturados da Tabela TACO.
* **Prototipação:** Figma (alta fidelidade).

---

## 🚀 Como Executar o Projeto Localmente

### Pré-requisitos
* **Android Studio** (Ladybug ou superior)
* **JDK 17+**
* Dispositivo físico ou emulador com **Android 12 (API 31) ou superior**

### Passo a passo

1. **Clone este repositório:**
   ```bash
   git clone [https://github.com/spetil/UpFit-TCC.git](https://github.com/spetil/UpFit-TCC.git)
   cd UpFit-TCC
