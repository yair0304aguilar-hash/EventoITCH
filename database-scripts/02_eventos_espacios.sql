USE eventostec;
SET FOREIGN_KEY_CHECKS=0;

-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `colorIdentificador` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `estado` int DEFAULT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (2,'#00d5ff','+pjhgytdx',1,'Deportivo'),(3,'#9b0808','afnkldknlskl',1,'Academico'),(4,'#000000','adjso',1,'Cultural');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

CREATE TABLE `agendas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estadoDisponibilidad` varchar(255) DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `horaFin` time DEFAULT NULL,
  `horaInicio` time DEFAULT NULL,
  `espacio_id` int DEFAULT NULL,
  `evento_id` int DEFAULT NULL,
  `fecha_fin` date DEFAULT NULL,
  `fecha_inicio` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrf26kij7na7hb39bi1969b30b` (`espacio_id`),
  KEY `FKad372towhnw7fmmlb4o6sqew1` (`evento_id`),
  CONSTRAINT `FKad372towhnw7fmmlb4o6sqew1` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKrf26kij7na7hb39bi1969b30b` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `agendas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estadoDisponibilidad` varchar(255) DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `horaFin` time DEFAULT NULL,
  `horaInicio` time DEFAULT NULL,
  `espacio_id` int DEFAULT NULL,
  `evento_id` int DEFAULT NULL,
  `fecha_fin` date DEFAULT NULL,
  `fecha_inicio` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrf26kij7na7hb39bi1969b30b` (`espacio_id`),
  KEY `FKad372towhnw7fmmlb4o6sqew1` (`evento_id`),
  CONSTRAINT `FKad372towhnw7fmmlb4o6sqew1` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKrf26kij7na7hb39bi1969b30b` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Table structure for table `agendas`
--

DROP TABLE IF EXISTS `agendas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agendas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estadoDisponibilidad` varchar(255) DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `horaFin` time DEFAULT NULL,
  `horaInicio` time DEFAULT NULL,
  `espacio_id` int DEFAULT NULL,
  `evento_id` int DEFAULT NULL,
  `fecha_fin` date DEFAULT NULL,
  `fecha_inicio` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrf26kij7na7hb39bi1969b30b` (`espacio_id`),
  KEY `FKad372towhnw7fmmlb4o6sqew1` (`evento_id`),
  CONSTRAINT `FKad372towhnw7fmmlb4o6sqew1` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKrf26kij7na7hb39bi1969b30b` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agendas`
--

LOCK TABLES `agendas` WRITE;
/*!40000 ALTER TABLE `agendas` DISABLE KEYS */;
INSERT INTO `agendas` VALUES (1,'CONFIRMADO','2026-11-03','20:24:00','08:23:00',3,1,'2026-11-27','2026-11-19'),(2,'CONFIRMADO','2026-11-05','18:30:00','16:30:00',2,3,'2026-11-27','2026-11-27'),(4,'CONFIRMADO',NULL,'09:00:00','07:00:00',2,5,'2026-12-01','2026-12-01'),(5,'CONFIRMADO',NULL,'12:30:00','09:00:00',6,6,'2026-12-04','2026-12-01'),(6,'CONFIRMADO',NULL,'23:55:00','20:55:00',5,4,'2026-11-30','2026-11-30'),(7,'CONFIRMADO',NULL,'16:00:00','15:00:00',2,7,'2026-12-10','2026-12-10'),(9,'CONFIRMADO',NULL,'11:00:00','08:30:00',6,6,'2026-12-25','2026-12-21'),(10,'CONFIRMADO',NULL,'12:30:00','10:15:00',2,4,'2026-12-18','2026-12-14'),(12,'CONFIRMADO',NULL,'12:30:00','10:00:00',5,5,'2026-12-14','2026-12-14'),(13,'CONFIRMADO',NULL,'18:00:00','08:00:00',3,1,'2026-12-30','2026-12-26');
/*!40000 ALTER TABLE `agendas` ENABLE KEYS */;
UNLOCK TABLES;

SET FOREIGN_KEY_CHECKS=1;

