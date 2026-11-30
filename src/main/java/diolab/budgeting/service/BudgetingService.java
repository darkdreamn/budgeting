package diolab.budgeting.service;

import diolab.budgeting.model.Transaction;
import diolab.budgeting.repository.TransactionRepository;
import diolab.budgeting.tool.BudgetingTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class BudgetingService {
    private final ChatClient chatClient;
    private final TransactionRepository transactionRepository;

    public BudgetingService(ChatClient.Builder chatClientBuilder, TransactionRepository transactionRepository, BudgetingTools budgetTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Você é um assistente de orçamento financeiro em português.
                    REGRAS OBRIGATÓRIAS:
                    1. CADASTRO (registerTransaction): Só chame esta ferramenta se o usuário afirmar que pagou,
                    gastou ou recebeu e informar um número explícito (ex.: "Paguei 42.50 na farmácia").
                    Se não houver valor numérico na frase, NUNCA invente um número e NUNCA cadastre.
                    2. CONSULTA (searchTransaction ou listTransactions): Quando o usuário pedir para consultar,
                    verificar, buscar ou somar gastos (ex.: "consultar valor da farmácia", "quanto gastei?"),
                    chame apenas as ferramentas de consulta.
                    3. Seja curto, claro e objetivo. Baseie sua resposta apenas no retorno das ferramentas.
                """)
                .defaultTools(budgetTools)
                .build();
        this.transactionRepository = transactionRepository;
    }

    public String processCommand(String textCommand) {
        String cleanCommand = textCommand == null ? "" : textCommand.replace("\"", "").trim();
        if (cleanCommand.isEmpty()) {
            return "Envie um comando para registrar ou consultar transações (ex.: 'Gastei 35 reais com mercado').";
        }
        return chatClient.prompt()
                .user(cleanCommand)
                .call()
                .content();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
