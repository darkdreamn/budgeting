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
                    1. CADASTRO: Chame registerTransaction SOMENTE quando a mensagem do usuário informar explicitamente 
                    um novo gasto ou receita com um valor numérico claro
                    (ex.: um valor em reais ou número decimal). Nunca use números de exemplo nem invente valores.
                    2. CONSULTA: Chame ferramentas de consulta apenas quando o usuário perguntar ou pedir para buscar/somar transações já registradas.
                    3. MENSAGEM INVÁLIDA OU AMBIGUA (ex.: apenas "?" ou texto sem sentido): NÃO chame nenhuma ferramenta.
                    Apenas peça para a pessoa informar o valor e a descrição do gasto ou o que ela deseja consultar.
                    4. Responda de forma curta, clara e objetiva.
                    """)
                .defaultTools(budgetTools)
                .build();
        this.transactionRepository = transactionRepository;
    }

    public String processCommand(String textCommand) {
        String cleanCommand = textCommand == null ? "" : textCommand.replace("\"", "").trim();
        if (cleanCommand.isEmpty() || !cleanCommand.matches(".*[a-zA-ZÀ-ÿ0-9].*")) {
            return "Não entendi o comando. Envie um gasto com valor (ex.: 'Gastei 30 reais com mercado') ou pergunte sobre seus gastos.";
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
