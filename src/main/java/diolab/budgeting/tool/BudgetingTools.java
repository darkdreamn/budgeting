package diolab.budgeting.tool;

import diolab.budgeting.model.Transaction;
import diolab.budgeting.repository.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BudgetingTools {
    private final TransactionRepository repository;

    public BudgetingTools(TransactionRepository repository) {
        this.repository = repository;
    }

    @Tool(description = """
            Consulta e soma transações já registradas filtrando por termo na descrição ou categoria.
            Use APENAS para perguntas e consultas, nunca para cadastrar.
            """)
    public String searchTransaction(String keyword) {
        if(keyword == null || keyword.isBlank()) {
            return "Informe um termo ou categoria para consultar.";
        }
        String term = keyword.trim().toLowerCase();
        List<Transaction> matches = repository.findAll().stream()
                .filter(t -> (t.getDescription() != null && t.getDescription().toLowerCase().contains(term))
                || (t.getType() != null && t.getType().toLowerCase().contains(term)))
                .toList();

        if(matches.isEmpty()) {
            return "Nenhuma transação encontrada para: " + keyword;
        }

        BigDecimal total = matches.stream()
                .map(Transaction::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return "Encontradas " + matches.size() + " transação(ões) para '" + keyword
                + "'. Total: R$ " + total + ". Detalhes: " + matches;
    }

    @Tool(description = """
            Registrar uma nova transação financeira no banco de dados.
            USE SOMENTE se o usuário informou explicitamente um valor numérico na mensagem (ex.: 42.50).
            NUNCA invente ou estime valores e NUNCA use para consultas.
            """)
    public String registerTransaction(String description, BigDecimal value, String type) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            return "Erro: valor numérico explícito não informado. Não foi salvo.";
        }
        String cleanDescription = (description == null || description.isBlank()) ? "Transação" : description.trim();
        String cleanType = (type == null || type.isBlank()) ? "Geral" : type.trim();

        Transaction saved = repository.save(new Transaction(cleanDescription, value, cleanType));
        return "Transação salva com ID " + saved.getId() + ": " + saved.getDescription()
                + " | Valor: " + saved.getValue() + " | Categoria: " + saved.getType();
    }

    @Tool(description = "Lista todas as transações financeiras registradas para consultas, resumos ou cálculo de gastos.")
    public List<Transaction> listTransactions() {
        return repository.findAll();
    }
}
