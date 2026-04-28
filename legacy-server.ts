import express from "express";
import { createServer as createViteServer } from "vite";
import Database from "better-sqlite3";
import jwt from "jsonwebtoken";
import bcrypt from "bcryptjs";
import path from "path";

const db = new Database("heritage.db");
const JWT_SECRET = process.env.JWT_SECRET || "bharat_heritage_secret_key_2024";

// Initialize Database
db.exec(`
  CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('admin', 'enthusiast', 'creator', 'guide')),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
  );

  CREATE TABLE IF NOT EXISTS monuments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    location TEXT NOT NULL,
    description TEXT,
    travel_info TEXT,
    image_url TEXT,
    video_url TEXT,
    verified BOOLEAN DEFAULT 0,
    created_by INTEGER,
    FOREIGN KEY(created_by) REFERENCES users(id)
  );

  CREATE TABLE IF NOT EXISTS articles (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    content TEXT NOT NULL,
    author_id INTEGER,
    status TEXT DEFAULT 'pending' CHECK(status IN ('pending', 'approved', 'rejected')),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(author_id) REFERENCES users(id)
  );

  CREATE TABLE IF NOT EXISTS discussions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    topic TEXT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(user_id) REFERENCES users(id)
  );
`);

// Seed initial users if empty
const userCount = db.prepare("SELECT count(*) as count FROM users").get() as { count: number };
if (userCount.count === 0) {
  const salt = bcrypt.genSaltSync(10);
  const adminPass = bcrypt.hashSync("admin123", salt);
  const enthusiastPass = bcrypt.hashSync("user123", salt);
  const creatorPass = bcrypt.hashSync("creator123", salt);
  const guidePass = bcrypt.hashSync("guide123", salt);

  db.prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)").run("Admin User", "admin@bharat.com", adminPass, "admin");
  db.prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)").run("Cultural Enthusiast", "user@bharat.com", enthusiastPass, "enthusiast");
  db.prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)").run("Content Creator", "creator@bharat.com", creatorPass, "creator");
  db.prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)").run("Tour Guide", "guide@bharat.com", guidePass, "guide");

  // Seed some monuments
  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Taj Mahal", "Agra, Uttar Pradesh", 
      "A beautiful white marble monument built by Shah Jahan for his wife Mumtaz. One of the Seven Wonders of the World and symbol of love. Famous for its symmetry, gardens, and marble carvings.", 
      "Nearest airport: Delhi. From Delhi → train/car (3–4 hrs). International tourists usually land at Indira Gandhi International Airport.",
      "https://images.unsplash.com/photo-1564507592333-c60657ece523?ixlib=rb-4.0.3&auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Hampi", "Vijayanagara, Karnataka", 
      "Ancient capital of the Vijayanagara Empire. Known for stone temples, ruins, and giant boulders. Very peaceful and historic place.", 
      "Nearest airport: Hubballi or Bengaluru. Train to Hospet → auto/bus to Hampi.",
      "https://images.unsplash.com/photo-1620766182966-c6eb5ed2b788?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Qutub Minar", "Delhi", 
      "Tallest brick minaret in the world. Built in 12th century by Qutb-ud-din Aibak. Known for Islamic architecture and carvings.", 
      "Located inside Delhi city. Metro, cab, or bus from airport.",
      "https://images.unsplash.com/photo-1585506942812-e72b29cef752?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Ajanta Caves", "Aurangabad, Maharashtra", 
      "Buddhist caves with ancient paintings and sculptures. Over 2,000 years old. Famous for storytelling wall paintings.", 
      "Nearest airport: Aurangabad. Bus/taxi from Aurangabad (2 hrs).",
      "https://images.unsplash.com/photo-1626593129995-99882990664e?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Konark Sun Temple", "Puri, Odisha", 
      "Temple shaped like a giant chariot of the Sun God. Famous for detailed stone wheels and carvings. UNESCO World Heritage Site.", 
      "Nearest airport: Bhubaneswar. Car/bus (1.5 hrs).",
      "https://images.unsplash.com/photo-1628150493123-28689949d560?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Red Fort", "Delhi", 
      "Mughal fort built by Shah Jahan. India’s Independence Day celebration happens here. Known for red sandstone walls.", 
      "Inside Delhi city. Metro, cab, auto available.",
      "https://images.unsplash.com/photo-1585135497273-1a86b09fe70e?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Amer Fort", "Jaipur, Rajasthan", 
      "Beautiful Rajput palace-fort with mirror work and elephant rides. Mix of Hindu and Mughal architecture.", 
      "Nearest airport: Jaipur. Taxi or bus from city.",
      "https://images.unsplash.com/photo-1590050752117-23a9d8683c3e?auto=format&fit=crop&w=1200&q=80", 1);

  db.prepare("INSERT INTO monuments (name, location, description, travel_info, image_url, verified) VALUES (?, ?, ?, ?, ?, ?)")
    .run("Khajuraho Group of Monuments", "Chhatarpur, Madhya Pradesh", 
      "Famous for artistic sculptures and temple carvings. Built by Chandela dynasty. UNESCO World Heritage Site.", 
      "Khajuraho has a small airport. Train to Jhansi + road travel is also common.",
      "https://images.travelandleisureasia.com/wp-content/uploads/sites/5/2025/06/25125602/khajuraho-fi.jpeg?tr=w-1200,q-60", 1);
}

async function startServer() {
  const app = express();
  app.use(express.json());

  // One-time update for monument images
  const updates = [
    { name: "Taj Mahal", url: "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=1200&q=80" },
    { name: "Hampi", url: "https://images.unsplash.com/photo-1620766182966-c6eb5ed2b788?auto=format&fit=crop&w=1200&q=80" },
    { name: "Qutub Minar", url: "https://lh3.googleusercontent.com/gps-cs-s/AHVAweqGPCSnt83eIta2P_ojs_Oc7YCd8dsBa1yAQgd1GWFhesK0VWon5qkr338MYgYSuz24gCydiUnccXNB-CdYQkYcgPA34kgBsB4TvY72SAN86PWUmuvZECDtFlVBz-8f3rsqo6Xu=s1360-w1360-h1020-rw" },
    { name: "Ajanta Caves", url: "https://s7ap1.scene7.com/is/image/incredibleindia/ajanta-caves-chhatrapati-sambhaji-nagar-maharashtra-attr-hero-2?qlt=82&ts=1727010576169" },
    { name: "Konark Sun Temple", url: "https://melangeoftales.com/wp-content/uploads/2020/02/IMG_1116-01-scaled.jpeg" },
    { name: "Red Fort", url: "https://cdn.britannica.com/20/189820-050-D650A54D/Red-Fort-Old-Delhi-India.jpg" },
    { name: "Amer Fort", url: "https://www.travelwithcg.com/wp-content/uploads/2021/02/Ganesh-Pol-scaled.jpg" },
    { name: "Khajuraho Group of Monuments", url: "https://images.travelandleisureasia.com/wp-content/uploads/sites/5/2025/06/25125602/khajuraho-fi.jpeg?tr=w-1200,q-60" }
  ];

  const updateStmt = db.prepare("UPDATE monuments SET image_url = ? WHERE name = ?");
  updates.forEach(u => updateStmt.run(u.url, u.name));

  // Auth Middleware
  const authenticate = (req: any, res: any, next: any) => {
    const token = req.headers.authorization?.split(" ")[1];
    if (!token) return res.status(401).json({ error: "Unauthorized" });
    try {
      req.user = jwt.verify(token, JWT_SECRET);
      next();
    } catch (e) {
      res.status(401).json({ error: "Invalid token" });
    }
  };

  // API Routes
  app.post("/api/auth/register", (req, res) => {
    const { name, email, password, role } = req.body;
    try {
      const salt = bcrypt.genSaltSync(10);
      const hashedPassword = bcrypt.hashSync(password, salt);
      const result = db.prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)").run(name || email.split('@')[0], email, hashedPassword, role || 'enthusiast');
      const user = db.prepare("SELECT * FROM users WHERE id = ?").get(result.lastInsertRowid) as any;
      const token = jwt.sign({ id: user.id, role: user.role, name: user.name }, JWT_SECRET);
      res.json({ token, user: { id: user.id, name: user.name, role: user.role, email: user.email } });
    } catch (e: any) {
      if (e.message.includes("UNIQUE constraint failed")) {
        res.status(400).json({ error: "Email already exists" });
      } else {
        res.status(500).json({ error: "Registration failed" });
      }
    }
  });

  app.post("/api/auth/login", (req, res) => {
    const { email, password, role } = req.body;
    const user = db.prepare("SELECT * FROM users WHERE email = ? AND role = ?").get(email, role) as any;
    if (user && bcrypt.compareSync(password, user.password)) {
      const token = jwt.sign({ id: user.id, role: user.role, name: user.name }, JWT_SECRET);
      res.json({ token, user: { id: user.id, name: user.name, role: user.role, email: user.email } });
    } else {
      res.status(401).json({ error: "Invalid credentials" });
    }
  });

  app.post("/api/auth/change-password", authenticate, (req: any, res) => {
    const { newPassword } = req.body;
    try {
      const salt = bcrypt.genSaltSync(10);
      const hashedPassword = bcrypt.hashSync(newPassword, salt);
      db.prepare("UPDATE users SET password = ? WHERE id = ?").run(hashedPassword, req.user.id);
      res.json({ success: true, message: "Password updated successfully" });
    } catch (e) {
      res.status(500).json({ error: "Failed to update password" });
    }
  });

  app.get("/api/monuments", (req, res) => {
    const monuments = db.prepare("SELECT * FROM monuments WHERE verified = 1").all();
    res.json(monuments);
  });

  app.get("/api/admin/users", authenticate, (req: any, res) => {
    if (req.user.role !== 'admin') return res.status(403).json({ error: "Forbidden" });
    const users = db.prepare("SELECT id, name, email, role FROM users").all();
    res.json(users);
  });

  app.get("/api/articles", (req, res) => {
    const articles = db.prepare(`
      SELECT articles.*, users.name as author_name 
      FROM articles 
      JOIN users ON articles.author_id = users.id 
      WHERE status = 'approved'
    `).all();
    res.json(articles);
  });

  app.post("/api/articles", authenticate, (req: any, res) => {
    const { title, content } = req.body;
    db.prepare("INSERT INTO articles (title, content, author_id) VALUES (?, ?, ?)").run(title, content, req.user.id);
    res.json({ success: true });
  });

  app.get("/api/discussions", (req, res) => {
    const discussions = db.prepare(`
      SELECT discussions.*, users.name as user_name 
      FROM discussions 
      JOIN users ON discussions.user_id = users.id
    `).all();
    res.json(discussions);
  });

  app.post("/api/discussions", authenticate, (req: any, res) => {
    const { topic, content } = req.body;
    db.prepare("INSERT INTO discussions (user_id, topic, content) VALUES (?, ?, ?)").run(req.user.id, topic, content);
    res.json({ success: true });
  });

  // Vite middleware for development
  if (process.env.NODE_ENV !== "production") {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: "spa",
    });
    app.use(vite.middlewares);
  } else {
    app.use(express.static(path.join(__dirname, "dist")));
    app.get("*", (req, res) => {
      res.sendFile(path.join(__dirname, "dist", "index.html"));
    });
  }

  const PORT = 3000;
  app.listen(PORT, "0.0.0.0", () => {
    console.log(`Server running on http://localhost:${PORT}`);
  });
}

startServer();
