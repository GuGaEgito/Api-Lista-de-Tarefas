package api;

import static spark.Spark.*;

import com.google.gson.Gson;
import dao.TarefaDAO;
import model.Tarefa;

import java.util.HashMap;
import java.util.Map;

public class TarefaApi {

    private static final TarefaDAO dao = new TarefaDAO();
    private static final Gson gson = new Gson();
    private static final String APPLICATION_JSON = "application/json";

    public static void main(String[] args) {

        port(4567);

        after((req, res) -> {
            res.type(APPLICATION_JSON);
        });

        get("/", (req, res) -> {
            Map<String, Object> status = new HashMap<>();
            status.put("status", "ok");
            status.put("mensagem", "API Lista de Tarefas rodando");
            return gson.toJson(status);
        });

        get("/tarefas", (req, res) -> gson.toJson(dao.listarTodas()));

        get("/tarefas/:id", (req, res) -> {
            long id = Long.parseLong(req.params(":id"));
            Tarefa t = dao.buscarPorId(id);

            if (t == null) {
                res.status(404);
                return gson.toJson(erro("Tarefa não encontrada"));
            }
            return gson.toJson(t);
        });

        post("/tarefas", (req, res) -> {
            Tarefa nova = gson.fromJson(req.body(), Tarefa.class);

            if (nova == null || nova.getDescricao() == null || nova.getDescricao().trim().isEmpty()) {
                res.status(400);
                return gson.toJson(erro("Descrição é obrigatória"));
            }

            nova.setId(0);
            Tarefa criada = dao.criar(nova);

            res.status(201);
            return gson.toJson(criada);
        });

        put("/tarefas/:id", (req, res) -> {
            long id = Long.parseLong(req.params(":id"));
            Tarefa atualizada = gson.fromJson(req.body(), Tarefa.class);

            boolean ok = dao.atualizar(id, atualizada);
            if (!ok) {
                res.status(404);
                return gson.toJson(erro("Tarefa não encontrada"));
            }

            return gson.toJson(dao.buscarPorId(id));
        });

        delete("/tarefas/:id", (req, res) -> {
            long id = Long.parseLong(req.params(":id"));
            boolean ok = dao.deletar(id);

            if (!ok) {
                res.status(404);
                return gson.toJson(erro("Tarefa não encontrada"));
            }

            res.status(204);
            return "";
        });
    }

    private static Map<String, String> erro(String msg) {
        Map<String, String> m = new HashMap<>();
        m.put("erro", msg);
        return m;
    }
}
