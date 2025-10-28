package api;

import static spark.Spark.*;

import com.google.gson.Gson;
import dao.ProdutoDAO;
import dao.CategoriaDAO;
import model.Produto;
import model.Categoria;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiProduto {

    private static final ProdutoDAO produtoDAO = new ProdutoDAO();
    private static final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private static final Gson gson = new Gson();

    private static final String APPLICATION_JSON = "application/json";

    public static void main(String[] args) {

        // Porta fixa
        port(4568);

        // Deixa toda resposta como JSON
        after((req, res) -> {
            res.type(APPLICATION_JSON);
        });

        // ========= PRODUTOS =========

        // GET /produtos
        get("/produtos", (req, res) -> {
            List<Produto> lista = produtoDAO.buscarTodos();
            return gson.toJson(lista);
        });

        // GET /produtos/:id
        get("/produtos/:id", (req, res) -> {
            Long id = Long.parseLong(req.params(":id"));
            Produto p = produtoDAO.buscarPorId(id);

            if (p == null) {
                res.status(404);
                return gson.toJson(erro("Produto não encontrado"));
            }

            return gson.toJson(p);
        });

        // POST /produtos
        // JSON esperado:
        // {
        //   "nome": "Notebook",
        //   "preco": 3999.90,
        //   "estoque": 10,
        //   "categoriaId": 1
        // }
        post("/produtos", (req, res) -> {
            Produto novo = gson.fromJson(req.body(), Produto.class);
            Produto criado = produtoDAO.inserir(novo);
            res.status(201);
            return gson.toJson(criado);
        });

        // PUT /produtos/:id
        put("/produtos/:id", (req, res) -> {
            Long id = Long.parseLong(req.params(":id"));
            Produto dados = gson.fromJson(req.body(), Produto.class);

            boolean ok = produtoDAO.atualizar(id, dados);
            if (!ok) {
                res.status(404);
                return gson.toJson(erro("Produto não encontrado"));
            }

            Produto atualizado = produtoDAO.buscarPorId(id);
            return gson.toJson(atualizado);
        });

        // DELETE /produtos/:id
        delete("/produtos/:id", (req, res) -> {
            Long id = Long.parseLong(req.params(":id"));

            boolean ok = produtoDAO.deletar(id);
            if (!ok) {
                res.status(404);
                return gson.toJson(erro("Produto não encontrado"));
            }

            res.status(204); // No Content
            return "";
        });

        // ========= CATEGORIAS =========

        // GET /categorias
        get("/categorias", (req, res) -> {
            List<Categoria> lista = categoriaDAO.buscarTodas();
            return gson.toJson(lista);
        });

        // POST /categorias
        // JSON esperado:
        // { "nome": "Eletrônicos" }
        post("/categorias", (req, res) -> {
            Categoria nova = gson.fromJson(req.body(), Categoria.class);
            Categoria criada = categoriaDAO.inserir(nova);
            res.status(201);
            return gson.toJson(criada);
        });

        // GET /categorias/:id/produtos
        get("/categorias/:id/produtos", (req, res) -> {
            Long categoriaId = Long.parseLong(req.params(":id"));
            List<Produto> lista = produtoDAO.buscarPorCategoria(categoriaId);
            return gson.toJson(lista);
        });
    }

    private static Map<String, String> erro(String msg) {
        Map<String, String> m = new HashMap<>();
        m.put("erro", msg);
        return m;
    }
}
