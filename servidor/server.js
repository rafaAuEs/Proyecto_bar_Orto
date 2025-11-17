// Imports
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');

// Variables
const app = express();
const PORT = 3000;
const MONGO_URI = 'mongodb://localhost:27017/bar_orto_db';

// Middlewares
app.use(cors());
app.use(express.json());

// Conexión a la base de datos MongoDB
mongoose.connect(MONGO_URI)
    .then(() => console.log("Conectado a MongoDB exitosamente."))
    .catch(err => console.error("Error al conectar a MongoDB:", err));

// Definir el Schema y Modelo para los Pedidos
const productoSchema = new mongoose.Schema({
    nombre: String,
    precio: Number
});

const pedidoSchema = new mongoose.Schema({
    numeroMesa: { type: Number, required: true },
    total: { type: Number, required: true },
    productos: [productoSchema],
    fecha: { type: Date, default: Date.now },
    estado: {
        type: String,
        enum: ['pendiente', 'servido', 'pagado'],
        default: 'pendiente'
    }
});

const Pedido = mongoose.model('Pedido', pedidoSchema); // Cambié el nombre a 'Pedido' para consistencia

// Definir las Rutas de la API
app.get('/', (req, res) => {
    res.send('¡API del Bar Orto funcionando!');
});

app.post('/pedidos', async (req, res) => {
    try {
        console.log("Datos recibidos para crear pedido:", req.body);
        const nuevoPedido = new Pedido(req.body);
        const pedidoGuardado = await nuevoPedido.save();
        console.log("Pedido guardado exitosamente:", pedidoGuardado);
        res.status(201).json(pedidoGuardado);
    } catch (error) {
        console.error("Error al guardar el pedido:", error);
        res.status(500).json({ message: 'Error interno del servidor al guardar el pedido' });
    }
});

// GET /pedidos/pendientes -> para que la cocina pida los pedidos que tiene que preparar
app.get('/pedidos/pendientes', async (req, res) => {
    try {
        // Buscar pedidos con estado 'pendiente'
        const pedidosPendientes = await Pedido.find({ estado: 'pendiente' }).sort({ fecha: 1 });
        res.json(pedidosPendientes);
    } catch (error) {
        console.error("Error al obtener los pedidos pendientes:", error);
        res.status(500).json({ message: 'Error interno del servidor al obtener los pedidos pendientes' });
    }
});

// PUT /pedidos/ :id/servir -> para que la cocina marque un pedido como servido
app.put('/pedidos/:id/servir', async (req, res) => {
    try {
        const pedidoId = await Pedido.findByIdAndUpdate(
            req.params.id,
            { estado: 'servido' },
            { new: true }
        );

        if (!pedidoId) {
            return res.status(404).json({ message: 'Pedido no encontrado' });
        }
        console.log("Pedido marcado como servido:", pedidoId._id);
        res.json(pedidoId);
    } catch (error) {
        console.error("Error al marcar el pedido como servido:", error);
        res.status(500).json({ message: 'Error interno del servidor al marcar el pedido como servido' });
    }
});

// GET /pedidos/servidos -> para que la tabley pregunte por el estado del pedido de una mesa.
app.get('/pedidos/servidos', async (req, res) => {
    try {
        // Buscar el último pedido no pagado por cada mesa
        const pedido = await Pedido.findOne({
            numeroMesa: req.params.numero,
            estado: { $in: ['pendiente', 'servido'] }
        }).sort({ fecha: -1 });

        if (!pedido) {
            return res.status(404).json({ message: 'No se encontraron pedidos para esta mesa' });
        }
        res.json(pedido);
    } catch (error) {
        console.error("Error al obtener el pedido servido:", error);
        res.status(500).json({ message: 'Error interno del servidor al obtener el pedido servido' });
    }
});

    // GET /pedidos/mesa/:numero -> Para que la tablet pregunte por el estado del pedido de una mesa.
    app.get('/pedidos/mesa/:numero', async (req, res) => {
        try {
            // Añadimos un log para ver si la petición llega
            console.log(`Buscando pedido activo para la mesa: ${req.params.numero}`);
            
            // Busca el último pedido que NO esté 'pagado' para esa mesa
            const pedido = await Pedido.findOne({
                numeroMesa: req.params.numero,
                estado: { $in: ['pendiente', 'servido'] } // Busca pedidos que estén pendientes O servidos
            }).sort({ fecha: -1 }); // El más reciente

            if (!pedido) {
                console.log(`No se encontró pedido activo para la mesa: ${req.params.numero}`);
                return res.status(404).json({ message: 'No hay pedido activo para esta mesa' });
            }

            // Si lo encuentra, lo devuelve
            console.log(`Encontrado pedido para la mesa ${req.params.numero} con estado: ${pedido.estado}`);
            res.json(pedido);

        } catch (error) {
            console.error("Error al obtener el pedido de la mesa:", error);
            res.status(500).json({ message: 'Error al obtener el pedido de la mesa' });
        }
    });
    

// Iniciar el servidor
app.listen(PORT, () => {
    console.log(`Servidor corriendo en http://localhost:${PORT}`);
});
