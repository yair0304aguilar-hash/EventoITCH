CREATE DATABASE IF NOT EXISTS eventostec CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eventostec;
SET FOREIGN_KEY_CHECKS=0;

CREATE TABLE `autenticacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `passwordHash` varchar(255) NOT NULL,
  `ultimoAcceso` datetime(6) DEFAULT NULL,
  `username` varchar(60) NOT NULL,
  `tipo_usuario_id` int NOT NULL,
  `usuario_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK84n6rgwrm0iog1d8scdkgxtiw` (`username`),
  UNIQUE KEY `UKga77oyo0cgt57uh4rv5jgdl2l` (`usuario_id`),
  KEY `FKqxuuulae70hdvmh76n4oaeof8` (`tipo_usuario_id`),
  CONSTRAINT `FKqhic72tdp7t19gkyluhr3n54i` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKqxuuulae70hdvmh76n4oaeof8` FOREIGN KEY (`tipo_usuario_id`) REFERENCES `tipo_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `asistencia` (
  `id` int NOT NULL AUTO_INCREMENT,
  `asistio` bit(1) DEFAULT NULL,
  `estudiante` varchar(255) DEFAULT NULL,
  `fechaHoraEntrada` datetime(6) DEFAULT NULL,
  `metodoValidacion` varchar(255) DEFAULT NULL,
  `evento_id` int DEFAULT NULL,
  `inscripcion_id` int DEFAULT NULL,
  `usuario_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKt39i88t2mqtjv3j9y0e645vx3` (`evento_id`),
  KEY `FKavy0dhb1wo06qssyx207j3b9b` (`inscripcion_id`),
  KEY `FK921jah0quga1ydbqmlalkpacr` (`usuario_id`),
  CONSTRAINT `FK921jah0quga1ydbqmlalkpacr` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKavy0dhb1wo06qssyx207j3b9b` FOREIGN KEY (`inscripcion_id`) REFERENCES `inscripciones` (`id`),
  CONSTRAINT `FKt39i88t2mqtjv3j9y0e645vx3` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Table structure for table `autenticacion`
--

DROP TABLE IF EXISTS `autenticacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `autenticacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `passwordHash` varchar(255) NOT NULL,
  `ultimoAcceso` datetime(6) DEFAULT NULL,
  `username` varchar(60) NOT NULL,
  `tipo_usuario_id` int NOT NULL,
  `usuario_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK84n6rgwrm0iog1d8scdkgxtiw` (`username`),
  UNIQUE KEY `UKga77oyo0cgt57uh4rv5jgdl2l` (`usuario_id`),
  KEY `FKqxuuulae70hdvmh76n4oaeof8` (`tipo_usuario_id`),
  CONSTRAINT `FKqhic72tdp7t19gkyluhr3n54i` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKqxuuulae70hdvmh76n4oaeof8` FOREIGN KEY (`tipo_usuario_id`) REFERENCES `tipo_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `autenticacion`
--

LOCK TABLES `autenticacion` WRITE;
/*!40000 ALTER TABLE `autenticacion` DISABLE KEYS */;
INSERT INTO `autenticacion` VALUES (1,'$2a$10$iLN3UDSMhcg8wof/ggR1LOeyNeybsDZ885tHKUF0gwlK.kGvnIm8q','2026-12-11 17:22:51.246180','admin',1,2),(2,'$2a$10$xt9DBYormXS6g2rxBllolOXudvsiddeAw0HVMdebQA/wQbtRq5m3G','2026-12-06 19:24:28.184357','carl12',4,3),(3,'$2a$10$YakLVIc.kk3RFgwQZaURYepCUenvWeD4V3ujXORfQhgzGkpZAD33K','2026-12-07 22:38:27.227259','yair23f',4,1),(4,'$2a$10$vgSwoFO1yaFSoVaDAmgXgel4hpaaEdipcleo.VvDWaVXExpW.1PyG','2026-12-01 07:17:01.823027','kevin21',2,4),(5,'$2a$10$uae67aq8YlrG/h24r3lcpOVez8R5F5Guf4jCOddMkL.KedoP5he0y','2026-11-27 20:07:36.527265','carreto1',3,5),(6,'$2a$10$sumxa5SjnnVlelBe3ZkmaucwOCHefAwhyTHbfVje4j38uQ/9b7vfu','2026-12-11 17:22:22.573584','cinty2',4,6),(7,'$2a$10$znNb/1dp8Cfqg.NPqPv9fexVv1iuRp0bOOC2KUffue1O1Md7i8eFy','2026-12-09 07:08:40.044207','perla0322',5,7);
/*!40000 ALTER TABLE `autenticacion` ENABLE KEYS */;
UNLOCK TABLES;

SET FOREIGN_KEY_CHECKS=1;

