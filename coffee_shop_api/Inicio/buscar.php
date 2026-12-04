<?php
// buscar.php
require_once __DIR__. '/../config/conexion.php';

header('Content-Type: application/json; charset=utf-8');

// 1. Limpieza de parámetros de entrada
$query = trim($_GET['q'] ?? '');
$id_usuario = filter_input(INPUT_GET, 'id_usuario', FILTER_VALIDATE_INT) ?: 1;

// Evitar búsquedas excesivamente largas
if (mb_strlen($query) > 100) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "error" => "El término de búsqueda es demasiado largo."
    ]);
    exit;
}

try {
    if ($query === '') {
        // MODO SUGERENCIAS
        $populares = $pdo->query("
            SELECT termino, veces 
            FROM v_busquedas_populares 
            LIMIT 5
        ")->fetchAll(PDO::FETCH_ASSOC);

        // Agrupamos por término para evitar sugerencias recientes repetidas
        $recientes = $pdo->prepare("
            SELECT termino 
            FROM busquedas 
            WHERE id_usuario = ? 
            GROUP BY termino 
            ORDER BY MAX(fecha) DESC 
            LIMIT 5
        ");
        $recientes->execute([$id_usuario]);

        echo json_encode([
            "success" => true,
            "populares" => $populares,
            "recientes" => $recientes->fetchAll(PDO::FETCH_ASSOC)
        ]);
    } else {
        // MODO BÚSQUEDA DE PRODUCTOS

        // Guardar en historial solo si tiene al menos 2 caracteres (evita basura como "a", "e")
        if (mb_strlen($query) >= 2) {
            $stmtInsert = $pdo->prepare("INSERT INTO busquedas (id_usuario, termino) VALUES (?, ?)");
            $stmtInsert->execute([$id_usuario, $query]);
        }

        // Escapar comodines SQL (% y _) para que se busquen literalmente
        $busquedaSegura = addcslashes($query, '%_');

        $stmtProd = $pdo->prepare("
            SELECT p.*, IF(f.id_usuario IS NOT NULL, 1, 0) AS es_favorito
            FROM productos p
            LEFT JOIN favoritos f 
                ON p.id_producto = f.id_producto 
                AND f.id_usuario = ?
            WHERE p.nombre LIKE ? 
              AND p.disponible = 1
            ORDER BY p.nombre ASC
        ");
        $stmtProd->execute([$id_usuario, "%{$busquedaSegura}%"]);

        echo json_encode([
            "success" => true,
            "resultados" => $stmtProd->fetchAll(PDO::FETCH_ASSOC)
        ]);
    }
} catch (PDOException $e) {
    // Registrar el error real en el servidor y devolver un mensaje seguro al cliente
    error_log("Error en buscar.php: " . $e->getMessage());
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "error" => "Ocurrió un error interno al procesar la búsqueda."
    ]);
}