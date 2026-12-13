-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: eventostec
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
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

--
-- Table structure for table `asistencia`
--

DROP TABLE IF EXISTS `asistencia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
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
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `asistencia`
--

LOCK TABLES `asistencia` WRITE;
/*!40000 ALTER TABLE `asistencia` DISABLE KEYS */;
INSERT INTO `asistencia` VALUES (11,_binary '','Carlos Perez','2026-11-26 20:56:12.848484','QR',1,19,3),(12,_binary '\0','Carlos Perez','2026-11-27 16:30:33.298652','QR',1,19,3),(13,_binary '','Yair Garcia Aguilar','2026-11-27 16:31:13.211980','QR',3,21,1),(48,_binary '\0','Yair Garcia Aguilar','2026-11-19 20:24:00.000000','SIN_REGISTRO',1,18,1),(49,_binary '\0','Yair Garcia Aguilar','2026-11-20 20:24:00.000000','SIN_REGISTRO',1,18,1),(50,_binary '\0','Yair Garcia Aguilar','2026-11-21 20:24:00.000000','SIN_REGISTRO',1,18,1),(51,_binary '\0','Yair Garcia Aguilar','2026-11-22 20:24:00.000000','SIN_REGISTRO',1,18,1),(52,_binary '\0','Yair Garcia Aguilar','2026-11-23 20:24:00.000000','SIN_REGISTRO',1,18,1),(53,_binary '\0','Yair Garcia Aguilar','2026-11-24 20:24:00.000000','SIN_REGISTRO',1,18,1),(54,_binary '\0','Yair Garcia Aguilar','2026-11-25 20:24:00.000000','SIN_REGISTRO',1,18,1),(55,_binary '\0','Yair Garcia Aguilar','2026-11-26 20:24:00.000000','SIN_REGISTRO',1,18,1),(56,_binary '\0','Yair Garcia Aguilar','2026-11-27 20:24:00.000000','SIN_REGISTRO',1,18,1),(57,_binary '\0','Carlos Perez','2026-11-19 20:24:00.000000','SIN_REGISTRO',1,19,3),(58,_binary '\0','Carlos Perez','2026-11-20 20:24:00.000000','SIN_REGISTRO',1,19,3),(59,_binary '\0','Carlos Perez','2026-11-21 20:24:00.000000','SIN_REGISTRO',1,19,3),(60,_binary '\0','Carlos Perez','2026-11-22 20:24:00.000000','SIN_REGISTRO',1,19,3),(61,_binary '\0','Carlos Perez','2026-11-23 20:24:00.000000','SIN_REGISTRO',1,19,3),(62,_binary '\0','Carlos Perez','2026-11-24 20:24:00.000000','SIN_REGISTRO',1,19,3),(63,_binary '\0','Carlos Perez','2026-11-25 20:24:00.000000','SIN_REGISTRO',1,19,3),(64,_binary '\0','Carlos Perez','2026-11-27 18:30:00.000000','SIN_REGISTRO',3,20,3),(66,_binary '','Cintya Hernández Hernández','2026-11-30 21:00:18.255530','QR',4,23,6),(67,_binary '','Yair Garcia Aguilar','2026-11-30 20:59:25.503770','QR',4,24,1),(68,_binary '','Carlos Perez','2026-11-30 20:59:58.590085','QR',4,25,3),(69,_binary '\0','Cintya Hernández Hernández','2026-12-01 12:30:00.000000','SIN_REGISTRO',6,22,6),(70,_binary '\0','Carlos Perez','2026-12-01 09:00:00.000000','SIN_REGISTRO',5,26,3),(71,_binary '','Cintya Hernández Hernández','2026-12-02 12:30:00.000000','QR',6,22,6),(72,_binary '','Cintya Hernández Hernández','2026-12-03 12:30:00.000000','QR',6,22,6),(73,_binary '','Cintya Hernández Hernández','2026-12-04 12:30:00.000000','QR',6,22,6),(74,_binary '\0','Yair Garcia Aguilar','2026-12-10 16:00:00.000000','SIN_REGISTRO',7,27,1),(75,_binary '\0','Perla Pérez Pérez','2026-12-10 16:00:00.000000','SIN_REGISTRO',7,28,7);
/*!40000 ALTER TABLE `asistencia` ENABLE KEYS */;
UNLOCK TABLES;

--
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

--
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

--
-- Table structure for table `clima`
--

DROP TABLE IF EXISTS `clima`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clima` (
  `id` int NOT NULL AUTO_INCREMENT,
  `alertaRiesgo` bit(1) NOT NULL,
  `ciudad` varchar(100) NOT NULL,
  `condicionClimatica` varchar(120) DEFAULT NULL,
  `fechaConsulta` datetime(6) NOT NULL,
  `latitud` double DEFAULT NULL,
  `longitud` double DEFAULT NULL,
  `probabilidadLluvia` double DEFAULT NULL,
  `temperatura` double DEFAULT NULL,
  `velocidadViento` double DEFAULT NULL,
  `evento_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK7k64vcadhrq4t60ctu0symq3` (`evento_id`),
  CONSTRAINT `FK7k64vcadhrq4t60ctu0symq3` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clima`
--

LOCK TABLES `clima` WRITE;
/*!40000 ALTER TABLE `clima` DISABLE KEYS */;
INSERT INTO `clima` VALUES (3,_binary '\0','Chilpancingo, Guerrero','Cielo despejado','2026-11-26 19:06:54.907071',17.5506,-99.5058,15,19.8,3.9,1),(5,_binary '\0','Chilpancingo, Guerrero','Chubascos / Lluvia intensa','2026-11-26 20:59:14.858906',17.5506,-99.5058,100,25.4,7.9,4),(8,_binary '\0','Chilpancingo, Guerrero','Cielo despejado','2026-11-27 20:41:56.283034',17.5506,-99.5058,16,25.2,8.5,5),(10,_binary '\0','Chilpancingo, Guerrero','Llovizna ligera','2026-11-30 20:55:34.404390',17.5506,-99.5058,100,24,6.9,4);
/*!40000 ALTER TABLE `clima` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `codigo_qr`
--

DROP TABLE IF EXISTS `codigo_qr`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `codigo_qr` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigoHash` varchar(255) NOT NULL,
  `fechaExpiracion` datetime(6) DEFAULT NULL,
  `fechaGeneracion` datetime(6) DEFAULT NULL,
  `fueUsado` bit(1) NOT NULL,
  `qrImagenBase64Url` text,
  `id_inscripcion` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6p2kneocot1i8ss4d74jm6rig` (`codigoHash`),
  UNIQUE KEY `UK450kljkxnhky8ximtqq4utsa1` (`id_inscripcion`),
  CONSTRAINT `FKaxvmn8ngcliyrpgl21yj6mhr7` FOREIGN KEY (`id_inscripcion`) REFERENCES `inscripciones` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `codigo_qr`
--

LOCK TABLES `codigo_qr` WRITE;
/*!40000 ALTER TABLE `codigo_qr` DISABLE KEYS */;
INSERT INTO `codigo_qr` VALUES (14,'217edeaeacf07cbfe24f594f92524d4598e5e8ecfa3723d5a738b3a3c0170128','2026-11-27 20:24:00.000000','2026-11-26 20:50:27.248233',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABt0lEQVR4Xu2XW44CMQwELc0BOFKuniPtASJ5Xe2wDCCxv7Q0FoKMXXw0foXIzzbj1fNiF9B2AW0X0CZgRtktj8x1y/wZ9bRwdcwGSELz+MF57MftNwJKVHkixopRMqV3xs0RKJkDpfLbAjgfJWcItK4dVYjzW01+OUDD4Dy9cHXMBfizWTJLYBXew2UDIBNdPceovVQTDSuAzwrdF0rUuQ7xaBwPQBqVI8nsM2PZCag2YYmwUFqmPOEG1Fn1RpkVmdos+VSTBkDK4jS+nkvOAzjYI7mrrnwlWdq9gO6RJV2Un7JWYt0A2X0UJ5vlqeQsAOUII1oMfcRk8wKWHvHcS07vfMUICFpmkB0SxCPtfx7FBkCd0Uj79CjG5v6wARhZtLwOnTWqLvonsAEoObaJ9Fbikty91uTXA9nXEvYIRuMATC9gkRqSpTQxBDpTVsA+7papf1JEga2AiSpdsdT+7JfF33N9zQdI7ifVNWPhLL2TiBuw6HqaRf3CKCjdhA2BA2mTUbCngSWQ7EdmV2nsq68XkLq3o7SvKETjrSa/HShdtL9e5KszdZLpAHyyC2i7gLYLaPsf+AUG15mCjx8w3gAAAABJRU5ErkJggg==',18),(15,'20dfc43377a58ff237fc473f4ce2eaa359309b1f46fd777e4891118a442b0e92','2026-11-27 20:24:00.000000','2026-11-26 20:50:34.059321',_binary '','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABvklEQVR4Xu2YW46DMAxFLbEAlsTWs6QuIJLH5zrtUDTq/PZKWCkKzunHxY8EIj/biKvnYjfQdgNtN9AmYETZnpsck5voqxdQv7mP7RHb44DidvmNgBJVnghWa76Jj90RKJlHKa2o1dwWaH+mQuYIpKKj1aMiJaXLbwSo/IeY5/ijP3w58LJRkarRS8tlA4zyoGtn0npVRIcVwFbSA9NSNbT5WzgWQMWI2+pgMw6RRO38HBwA6n1Ji8Cn8j8/BwuAVTHaUIa62ZtMB6B0DTEIVMoVVtpfMi2AfJa/1D1TburE4gNQOCtM5aQVEzvtjEYAMlntDiw3es/lbwCMIC4j+6AC3TLx+ADNxFMafvSenoMDMDYGzpQToToGWwHUCAFSyLp39V+sgBG8AC6xyf5IB9MW6QRQL4wSy33oU8NZpguwsZXQxKaiNt/7gwmQcqqDUS8dPswHaBtaqiYQSjYYK4A5Va83wQ4c1/U3GyDVxzrfCBzJRgS9gMn2QdUkp6zAfclJH4A7iQ0itTLQDiBMTJLEq3dbbfRGQOqg2K04OaLoes3JbwfIM33znJrIc/Shywf4ZDfQdgNtN9D2P/ADazSMOPttmKgAAAAASUVORK5CYII=',19),(16,'8297be99079194b6daa2ef1bd95f65e22162b68ab88c9990fa1f5817a89f973c','2026-11-27 18:30:00.000000','2026-11-27 16:26:30.030040',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABw0lEQVR4Xu2Y223EMAwECaiAK8mtuyQXIEDZWTqJzwiS3yxgwncnU6OPBV9Rav1ue909N3uAtgdoe4A2A3vJXmvYMavGsU1cvRcD6DNf+zjsfWnN0/4gQKLkqdrWsel9mK9XIiCZ23DgVjDQziWszMcBrYs0U8n8lHIRgHQVwOXB1XspwJfJvy0KB4GnKwZAJrpUO14rZBSRW0EOQKbhIfHOwlFDm9+FkwFolEymIRti0HsgNgv43N1IOclU+Rdio4Addf7LhEjRwW4yMwD513H2MW0NN+SrzAjAW1o49zwQW28UoN7bDzL12gK7LecAu8uErqUtq6Mn91jJAVZ1B3Z0yL2zD/hwDLDzi7OccsZ8Kgog2RDFHZDCJ1KuoCiA3TqvUSjtI4OjUQAMhTNc9cV8uafc/wfspHD0bXU68paTEUArQiZZp3gx5buCgoDpsXgOd8dO8fIiCGjbOzoEjsJXBH04BkBUeSYut+LuYNdgRQCLfFtuxWIof2SmAZPbE1Wz3JNxk3KRAG+IrZb53uVigHIrntwEi558uUZFAMt9mHhp7f8z2MN3EIAsA5OxuNMEPFaigN/sAdoeoO0B2v4GPgDkvZqQven4FwAAAABJRU5ErkJggg==',20),(17,'36def7157116aac57fd432ddb29c09755e7dd26abbe4a492423729529564c186','2026-11-27 18:30:00.000000','2026-11-27 16:28:12.170012',_binary '','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABsElEQVR4Xu2X0YnDQAxEBVtAStrWXZILWNDpaexkCcfd94BFCJb88jEZrWRH/h1HfFe+4gEUD6B4AEUDR1S8cmSuV+Y5xzkXJd2zAZJbxzhjxbzTq24ElKiqRN8tMl7XtyFQMmcZVJaVX7YAflWiZnMEqGNQ0nWcIK5VNwIQ1m32+bRYK+Ad1HuIfao+ADLR1XMssKlcYyBbAfRYXd4LpeGY28HxABJ1aMy2aQAfucm0ANqXsqx2Op8SOdjvZkD2EKPNqqDxdcJYAaRieNw61W+5tZwFQKiotY7ky0Ej4JLJYRHcD129GY2ASuv4Y9Y9irnY/wcTYLIN71EsjWtrOQtgdKf1kUEmY1m/cgKQM7TNtRNLI0rfMj2AhTRZFj27vlrOBGAPBn5VxssULVdyvQBN4FZKTsuhN70ATn2P4jJIjyiVrk2mBZAtrckS2996Q3cCFJhFMAeC9CPTAuA6Whqnphtv6RBZAXktRE69/Mq7D42AJV29UNoyJO8ynYDKEBu91n+T6QHQbCG/GGXTC0ha7pBSanE/OloBrY5b65bZo2xaAX/FAygeQPEAiv+BH0mnuqDLkXZLAAAAAElFTkSuQmCC',21),(18,'9d07c373a7d4745bd542664238bccf241dba29637a8daa105fc4e6f0c0d0754a','2026-12-04 12:30:00.000000','2026-11-30 20:37:25.615901',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABuUlEQVR4Xu2Y243DMAwECaiAlOTWXZILMMBwlrYhJ0Du9xYwoUt01ORjw5ecyN+2xqfnwx6g7QHaHqBNwBplrxyZ+yv3iLEtO64+swGSo3VskduS2Fpk+42AElWeiCW33tTrGi9HoGQuWuxtAeLFCjBHIJVyHa8dP/v2GwEqf2m81r38HYDLiFS9dZgOlw2ATHSpj9GQlXVDDc0HINPKPw2U6DqyAqh0mA2xSjk+dfseLIDONGo/a6YcMqPPXACcV5p11Yxc55SzAPrfbl91S1EdLbNMC4DQKNPwIxN+cGIEIE0eNtrjJf2sgFNmVRANmYNS2m8+wFksMqVctYL68wIGHQxLyofhTikJ9wF0J0HdQshqLErylHIWgJKtHmlVNR04tE9j0QIIrihg3QEUNyR7AR2p6Kdakk2teJLpArB0lLqrXK9GwK5pTryOG2+FL/igE9BG7ZRBMhaBrQBE0X75wSq6LaN0amIWQKrxcss6o4ZMNwA/MikfEk8pNzj3A0JLMnXyJdMCULJpLG6l8taKLYAk5dCows+O2lfh/HegVBEm3bLifKTSiDECftkDtD1A2wO0/Q28Aav+vLygPR35AAAAAElFTkSuQmCC',22),(19,'fffe946f1c5e0c82ac701eb5d5d2921bf372fdd0de4b1363dd339d7b91901e71','2026-11-30 23:55:00.000000','2026-11-30 20:55:58.553407',_binary '','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABs0lEQVR4Xu2XW2rEMAxFBV5AlpSte0lZgEHVuWpmzFDa316IGIIjn/m46JnI323Gp+fDHqDtAdoeoE3AjLIjR+Y6cvES/fQCkqs5rsgLsjxLTy+gRJUn4szrhBQfhyNQMs+R7Z+2ANKIUSkNxNoBqejoVnpVQe03AlT+U8z9+6E//HPgZeU/8aHxdtkAyETX0XrxU0TX6QVU1VeyDW7IOlk1tHc0HYBsVw0UicVdTaD1GgGVaQOM9iXVjHidjYCZUnoPFDx12FPOAejbUPvqlEPvNlA8gKFiWdpSKlKqoLlH0wGY5e8VazHis+I19OoFrO8mTJppPiJ8z0kLILtStKgkoyQk9i3TAqADy6iauxXzswKoF76hOs2m6oioeQGESa24R3xju0wLAIbXN/kh0wOQJzXfE5nqxrtMC0ACNdCr8DmHvg29gKW1amgUIrDcnYFOQBuiGlayMWWsAESFJmPqoyMVsk4/IyBVLKEtEZlF1g2TxQkg5Y7uve2fYiwBAnQQKW61pXgCyZ3aV2jv9QKSlKsnTfg1XHaZFoDUEaylQ/9ll+kA/GYP0PYAbQ/Q9jfwBbuTx7SD1GnMAAAAAElFTkSuQmCC',23),(20,'01db22e067f3553f211c6e71cfe6cef93b62d1a5ca9bf50894a1ebbdbbcd680e','2026-11-30 23:55:00.000000','2026-11-30 20:56:37.072818',_binary '','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABsElEQVR4Xu2XwY3DMAwECbgAl+TWVZILEMBwlkpg55H73gImdIFMjx8Lcild5O8Y8Z35igfoeICOB+gQMKJiz02JyUP0rxdQf3Mf26n8PuZejytvBFS+MhGHSPQWX6QhUDIPLfa2ANJYAeYIpKrT9dp4ZN95I0D2l8bPutvfAfhE610OWikbAJnokndCvdcmsgIUlcnELGdsGCfnV7H+O1AyDyxzRiJt6Igc/Z0RUIsydaexqdqVUhgjoL3fbdYtxyfQRkCWrj7QeaWWi5tMCwBRekul1ibZewGSCZa6n2w6FkOYD0CZsD/kwRzTm4tMC2D0+JJTsI9O9kX6ADV48Q6Vkl/a+KGZ5gMgc2uBTDBeFTPNACXrKKwe0yhWLLE+wDrN1zppuFJ6u6I4AHJKdJnm2/7zMuVMgOMtk+jC2QGJTaLJvq6EjnsroIPGA2YmDx75xAhgH1wXmcawOuLfn9kAqTlGm2EfkXfjWACdT41idRrCrz1pBITWpHBZXacO9ANSF5Wpf8kZa5frogWQtJxGcdeLX8R6AUGBAFSpQabeXmQ6AL/iAToeoOMBOv4GXtJbCLsS6lNoAAAAAElFTkSuQmCC',24),(21,'f59755f3462dbc16056a034987c1e54257a3bf3c5661fe9e648f2c8f81ea9ff7','2026-11-30 23:55:00.000000','2026-11-30 20:58:32.912343',_binary '','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABu0lEQVR4Xu2WUWrEMAxEBT6Aj+Sr+0g5gMHVG2WbdAvb3w5EZE12/PIhJI0d+3PMeFfe4gEqHqDiASoEzMjou0nYx8h/C6n2bID8rT7bEfuIJTLX0o2ATCqViJEvyZBmn9EdgUxz8OTfzuMJUK8UV4A5AlstR5sdkf0WwKduBNBkKtD1INWeC/AdVEpb45JsgJkSeuelqUY1RFYA9pWvOlB2ZhoEqxsQmnp0tA4czI4RgAnrHMn1BKr3vIAqTWJ0XeeWcn7lBODDVEonCBjxo+UsAIlja4IWmWrn1pMOQJ4gYkiTSuFjr098gBejNsPKNEfATsCsm8nSXUvHYrbfvrWcBZCHSKheoQJldswRG05AtVxkpdKB1XJ0IO9OgNLEtQaCrIzy3a3YAJCo8a+pqZbLr7yAhTRqWJouJ618wArAsnAA0hTMHC1VzQlAp1haJevGYgVUgLFiZcHOlaYFQFKanSzZ2OUGStkLQGTeR61KEH/2AiovcuTqy8iEfMASyH91Pupw1wT5AZiwru6tKnXzBwtg03KkyVa2HBeV+NWT/x2o8a/dBj85Fm9pOgCf4gEqHqDiASr+Br4AwkltbBE3SH8AAAAASUVORK5CYII=',25),(22,'4dff26ec7c5ec9e47d9f6d414332ff6afecbabbb348c78f4b01eb5d50048214f','2026-12-01 09:00:00.000000','2026-12-01 07:16:01.070925',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABsElEQVR4Xu2YUYrDMAxEBTlAjuSr+0g5QMA7b9TQ0l26vx2ISLeO/PZjkEY2rfU5Zr1n3uIGOm6g4wY6DMxS7Po7WO9rW/Mk1XsxgD7nvtYhbCm/9avzQYBEKbMdQ886RvEqvZHAWcMyh2XmArxsR9FygcByj1Esr7U4/+rJLwew+o6050Oq91KAjimNxRCQd16yMcBUm1EsVcfeX7+GWAawCJJyjWCmseo1sgD1W13J8hyoVp0E8E2noVTkQCBHZBjQeQvUFkBfV6IAdjeXzENYJSs7aEQBq/qKwmJsrlprzALwO3kdJaylFJg5lgTYJo2xS8tROPaCAPul6LEexdcRHwUwwR4ZA92BccDZpTmokUn6TVgWQJ5KyfvV9r+GQBKAZYyVz8TLQWGAXUOxnIdn72n/FGA01mfKybHCWMsCeHWBNu4n9VCtf0kCOqYtP3rdr1HARJWnlpRerpk9AYKAxb13eY6xZctIJvkg4LwuV0ww2x/JLz0ZBDjvOcZNnpMxELBr/POCJUvjm8xvBxYtN/sxP/x4LwegSt4qvD9YuAOjgE9xAx030HEDHf8DP8pnfXQHmTq6AAAAAElFTkSuQmCC',26),(23,'44d2bf3395f59f0b06e54150849a31ee1225392731509b936c0e5c79594a34eb','2026-12-10 16:00:00.000000','2026-12-07 22:13:32.637913',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABtklEQVR4Xu2XUY7CMAxELeUAHKlX75F6AKQwb0wQZVfs745Uq5TivH6M7IlDze+x12fmIy6g4wI6LqDDwF6K2xxOzGMbx3Yn1WsxgD732z6O0ioP/HzmgwCJUqYKdQLqtvc9EJBMlanIW2wmQL10F1ZLbBYw3XJeZYlXfuvJfw7Y/ruZdZ3tnwC8QvlNX4XGlYoBkIkuti8upWwi4BxgeomBgn2qjUMTRgHsWtqHcc0SqwxXFDA8EMVMmK0wDvcoYNrs9BjfXkW7IwhQem3CbRl4faKAvTwEMc5rIB5+MwrA+9jEZepTireCKECbGPVqscVYnML8ShCw4xpAx/PQeNqKMwDPEUtjqfyX6iQzARjYBLGzhwt8nXoyAKAu3rVQWq4RZ5W3nkwAkDnWn1nPR4ajlGYBd9u/7z4xuuUmEQTo85IJth6yAAvcePChkTTjfosCOhDbjFb56fmeAyCKgah829+HrnorVgQwu9Pa8hqLZKhgFuDxQZmeMi38tD8EAV0gxqKZnzIzANWLB8T2lIwCJi2HtGHLjHVizAKkCvu769o19Nv7eTIA+BYX0HEBHRfQ8TfwAJsviKJL0Z6eAAAAAElFTkSuQmCC',27),(24,'8693423b36dd1210b98784e01276a002b9e09cb1efb486eee06fde68d01be7b6','2026-12-10 16:00:00.000000','2026-12-09 07:09:25.087879',_binary '\0','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAPoAAAD6AQAAAACgl2eQAAABuElEQVR4Xu2YS46EMAxELeUAHImr50h9ACSPX5lmaBY92ykpFg2J81iU/EnoyO824+l52ALaFtC2gDYBM8q2HHLka6/ZgavXbID6Hdscr6hLY672GwElqjwRe2k8Yh9132ZsjkDJJEwhjbYAzpp0yByBVMrBxH5QQYzbbwQoRlPM+8LVay7AZROZ76XTZQPM8uBXHwvCVIlHE7ACmNZwqAlnMRitwAsI6kUaqw+LzIadAMpkNNY9Odnij1+ZHgBP7YaSiV1ijQB0qRunJAd19CHTAuCpeL0rqILFghWQKNKGnmpc4+zJjH2AyeHqLPwzcKdYJ4BkG9ehXU24W4EXwDOIVyhATd7K3wPAz1m3Vsm6rqDbodcDIECbar8wxa5JK2B2XDhoAaP3M+U8gNIVbOtJ4lH1NDG9ZAX0EaWbgFIuCZkdQMoFX08McPPKtALamHKv/VEhu6WcBYAoaSRSvblw7xd8gFSCDR3XKR81sXvKWQDyT3ov7YtxqJQcgeg/qSh/Ek8V5AhUK6aDqRUkqq2AJOVmn3hJuf4wfObkfwcqweL8t02RSiTfZToA32wBbQtoW0Db38APYvH02OdSnZYAAAAASUVORK5CYII=',28);
/*!40000 ALTER TABLE `codigo_qr` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `constancias`
--

DROP TABLE IF EXISTS `constancias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `constancias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `fechaEmision` datetime(6) NOT NULL,
  `folioUnico` varchar(60) NOT NULL,
  `plantillaUsada` varchar(80) DEFAULT NULL,
  `urlDocumentoPDF` varchar(255) DEFAULT NULL,
  `usuario_id` int NOT NULL,
  `evento_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8xs251ager294p241moa1jy79` (`folioUnico`),
  KEY `FKf9ri5q7prbqph8s53t0tf9mb8` (`usuario_id`),
  KEY `FKji2tm5hxt681f8t6xgbs2n213` (`evento_id`),
  CONSTRAINT `FKf9ri5q7prbqph8s53t0tf9mb8` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKji2tm5hxt681f8t6xgbs2n213` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `constancias`
--

LOCK TABLES `constancias` WRITE;
/*!40000 ALTER TABLE `constancias` DISABLE KEYS */;
INSERT INTO `constancias` VALUES (1,'2026-11-27 16:28:38.023416','EV-ITCH-2026-0001-2F90','OFICIAL_ITCH_2026','/constancias/pdf/3',1,3),(2,'2026-12-01 07:58:42.571881','EV-ITCH-2026-0002-5757','OFICIAL_ITCH_2026','/constancias/pdf/4',3,4),(3,'2026-12-11 17:21:06.412936','EV-ITCH-2026-0003-5D23','OFICIAL_ITCH_2026','/constancias/pdf/4',6,4);
/*!40000 ALTER TABLE `constancias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `espacios`
--

DROP TABLE IF EXISTS `espacios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `espacios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `capacidad` int DEFAULT NULL,
  `esAlAireLibre` bit(1) DEFAULT NULL,
  `estado` int DEFAULT NULL,
  `estadoEspacio` varchar(255) DEFAULT NULL,
  `fotoLugar` varchar(255) DEFAULT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `tipo` varchar(255) DEFAULT NULL,
  `ubicacionFisica` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `espacios`
--

LOCK TABLES `espacios` WRITE;
/*!40000 ALTER TABLE `espacios` DISABLE KEYS */;
INSERT INTO `espacios` VALUES (2,123,_binary '\0',1,'DISPONIBLE','sala-audiovisual.png','SalaAudioVisual','AULA','SalaAudioVisual'),(3,50,_binary '',1,'DISPONIBLE','Futbol.jpg','Cancha de Futbol','CANCHA','Derecha del Edificio V'),(4,80,_binary '',1,'DISPONIBLE','canchaBasquet.jfif','Cancha de Basquetbol','CANCHA','frente al edificio P'),(5,25,_binary '\0',1,'DISPONIBLE','R1-1.jpeg','Aula R1-R1','AULA','Edificio R1'),(6,20,_binary '\0',1,'DISPONIBLE','video-Wall-R1.jpeg','Video Wall R1','AULA','Edificio R1');
/*!40000 ALTER TABLE `espacios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eventos`
--

DROP TABLE IF EXISTS `eventos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eventos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cupoMaximo` int DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `esAlAireLibre` bit(1) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `organizador_id` int DEFAULT NULL,
  `titulo` varchar(255) DEFAULT NULL,
  `categoria_id` int DEFAULT NULL,
  `espacio_id` int DEFAULT NULL,
  `porcentajeAsistenciaMinimo` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4902nb0qmmg66q0hktoyyafli` (`categoria_id`),
  KEY `FK6am0pwu5x9uyx2d6803cjtbsm` (`espacio_id`),
  CONSTRAINT `FK4902nb0qmmg66q0hktoyyafli` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`),
  CONSTRAINT `FK6am0pwu5x9uyx2d6803cjtbsm` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eventos`
--

LOCK TABLES `eventos` WRITE;
/*!40000 ALTER TABLE `eventos` DISABLE KEYS */;
INSERT INTO `eventos` VALUES (1,30,'Torneo de partidos de futbol',_binary '','PROGRAMADO',0,'Torneo de futbol',2,3,80),(2,70,'deportivo ',_binary '','REPROGRAMADO',0,'torneo de basquet',2,4,80),(3,40,'Conferencia ',_binary '\0','PROGRAMADO',0,'Conferencia',3,2,100),(4,5,'Fundamentos de programación orientado a objetos ',_binary '\0','MANTENIDO',0,'Taller Programacion',3,5,100),(5,2,'gchfdxfgu',_binary '\0','PROGRAMADO',0,'Taller ',3,2,100),(6,10,'aprenden a construir robots completamente funcionales por su propia cuenta.',_binary '\0','PROGRAMADO',0,'Taller de Robotica',3,6,100),(7,30,'Informacion para los aulmnos proximos a realizar el servicio social de la carrera de ingeniera en sistemas computacionales e informatica',_binary '\0','PROGRAMADO',0,'Platica de Induccion Servicio Social (ISC-INF)',3,2,100);
/*!40000 ALTER TABLE `eventos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inscripciones`
--

DROP TABLE IF EXISTS `inscripciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado` varchar(30) NOT NULL,
  `fechaInscripcion` datetime(6) DEFAULT NULL,
  `id_evento` int NOT NULL,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKb6neo3lefsqs4r70kw99csbk0` (`id_evento`),
  KEY `FK_inscripcion_usuario` (`id_usuario`),
  CONSTRAINT `FK_inscripcion_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKb6neo3lefsqs4r70kw99csbk0` FOREIGN KEY (`id_evento`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inscripciones`
--

LOCK TABLES `inscripciones` WRITE;
/*!40000 ALTER TABLE `inscripciones` DISABLE KEYS */;
INSERT INTO `inscripciones` VALUES (18,'INSCRITO','2026-11-26 20:50:27.091799',1,1),(19,'INSCRITO','2026-11-26 20:50:34.051838',1,3),(20,'INSCRITO','2026-11-27 16:26:29.980333',3,3),(21,'INSCRITO','2026-11-27 16:28:12.142245',3,1),(22,'INSCRITO','2026-11-30 20:37:25.546189',6,6),(23,'INSCRITO','2026-11-30 20:55:58.540466',4,6),(24,'INSCRITO','2026-11-30 20:56:37.055665',4,1),(25,'INSCRITO','2026-11-30 20:58:32.910737',4,3),(26,'INSCRITO','2026-12-01 07:16:01.007786',5,3),(27,'INSCRITO','2026-12-07 18:29:46.202100',7,1),(28,'INSCRITO','2026-12-07 22:50:01.448064',7,7);
/*!40000 ALTER TABLE `inscripciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificaciones`
--

DROP TABLE IF EXISTS `notificaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificaciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `fechaEnvio` datetime(6) DEFAULT NULL,
  `leido` bit(1) NOT NULL,
  `mensaje` text NOT NULL,
  `tipo` varchar(20) NOT NULL,
  `titulo` varchar(150) NOT NULL,
  `usuario` varchar(150) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificaciones`
--

LOCK TABLES `notificaciones` WRITE;
/*!40000 ALTER TABLE `notificaciones` DISABLE KEYS */;
INSERT INTO `notificaciones` VALUES (16,'2026-11-26 20:50:27.260384',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Torneo de futbol','Yair Garcia Aguilar'),(17,'2026-11-26 20:50:34.076731',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Torneo de futbol','Carlos Perez'),(18,'2026-11-27 16:26:30.047632',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Conferencia','Carlos Perez'),(19,'2026-11-27 16:28:12.172914',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Conferencia','Yair Garcia Aguilar'),(20,'2026-11-30 20:37:25.623642',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Taller de Robotica','Cintya Hernández Hernández'),(21,'2026-11-30 20:55:58.553407',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Taller Programacion','Cintya Hernández Hernández'),(22,'2026-11-30 20:56:37.072818',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Taller Programacion','Yair Garcia Aguilar'),(23,'2026-11-30 20:58:32.912343',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Taller Programacion','Carlos Perez'),(24,'2026-12-01 07:16:01.085125',_binary '','Tu lugar está confirmado y tu código QR ya fue generado.','SISTEMA','Inscripción confirmada: Taller ','Carlos Perez'),(25,'2026-12-07 18:29:46.211636',_binary '','Tu solicitud de inscripción está pendiente de aprobación por el Organizador o Administrador.','SISTEMA','Solicitud enviada: Platica de Induccion Servicio Social (ISC-INF)','Yair Garcia Aguilar'),(26,'2026-12-07 22:13:32.712983',_binary '','Tu solicitud de inscripción fue aprobada y tu código QR ya está disponible.','EMAIL','Solicitud aceptada: Platica de Induccion Servicio Social (ISC-INF)','Yair Garcia Aguilar'),(27,'2026-12-07 22:50:01.462778',_binary '','Tu solicitud de inscripción está pendiente de aprobación por el Organizador o Administrador.','SISTEMA','Solicitud enviada: Platica de Induccion Servicio Social (ISC-INF)','Perla Pérez Pérez'),(28,'2026-12-09 07:09:25.130661',_binary '','Tu solicitud de inscripción fue aprobada y tu código QR ya está disponible.','EMAIL','Solicitud aceptada: Platica de Induccion Servicio Social (ISC-INF)','Perla Pérez Pérez');
/*!40000 ALTER TABLE `notificaciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reportes`
--

DROP TABLE IF EXISTS `reportes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reportes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `datosResumen` text,
  `fechaGeneracion` datetime(6) NOT NULL,
  `parametrosFiltro` varchar(255) DEFAULT NULL,
  `tipoReporte` varchar(80) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reportes`
--

LOCK TABLES `reportes` WRITE;
/*!40000 ALTER TABLE `reportes` DISABLE KEYS */;
INSERT INTO `reportes` VALUES (1,'Total registros: 1','2026-11-25 20:36:54.347236','Evento: Torneo de futbol | Rango: 2026-11-20 al 2026-11-28','ESTUDIANTES_EVENTO'),(2,'Total registros: 1','2026-11-26 19:31:05.748279','Evento: Torneo de futbol | Todas las fechas','ESTUDIANTES_EVENTO'),(3,'Total registros: 1','2026-11-26 20:00:48.328480','Todos los eventos | Todas las fechas','ASISTENCIA_GENERAL');
/*!40000 ALTER TABLE `reportes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipo_usuario`
--

DROP TABLE IF EXISTS `tipo_usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipo_usuario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(200) DEFAULT NULL,
  `estatus` int NOT NULL,
  `nombre` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6l2he8oq68541b8nx64khjbjv` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipo_usuario`
--

LOCK TABLES `tipo_usuario` WRITE;
/*!40000 ALTER TABLE `tipo_usuario` DISABLE KEYS */;
INSERT INTO `tipo_usuario` VALUES (1,'Control total de la plataforma EventoITCH',1,'ADMINISTRADOR'),(2,'Gestión de eventos, espacios, agenda, clima y reportes',1,'ORGANIZADOR'),(3,'Participación y organización de actividades académicas',1,'DOCENTE'),(4,'Inscripción a eventos, pase QR y descarga de constancias',1,'ESTUDIANTE'),(5,'Participante externo en eventos institucionales',1,'INVITADO');
/*!40000 ALTER TABLE `tipo_usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `estado` int NOT NULL,
  `fotografia` varchar(255) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  `numeroControl` varchar(20) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `id_tipo_usuario` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`),
  UNIQUE KEY `UKiygv98sub4xvc7ohsygvxcxtl` (`numeroControl`),
  KEY `FK170nu7ojtck1x6bul0glglmv5` (`id_tipo_usuario`),
  CONSTRAINT `FK170nu7ojtck1x6bul0glglmv5` FOREIGN KEY (`id_tipo_usuario`) REFERENCES `tipo_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'Garcia Aguilar','yair@gmail.com',1,'03eb1542-d073-4bc9-b8a5-5c78f1930c82.jpg','Yair','22342112','7471389050',4),(2,'Sistema ITCH','admin@itch.edu.mx',1,'a492ff66-575d-445a-9449-3d3a457acb34.jpg','Administrador','ADMIN001','',1),(3,'Perez','l22350180@chilpancingo.tecnm.mx',1,'a215b7ba-114e-48a9-83e3-7106d800d12d.jpg','Carlos','22350180','7471702199',4),(4,'Adame','l22342220@chilpancingo.tecnm.mx',1,'8a1f0619-9329-44c1-b291-c1f0a9be8ec4.jpg','Kevin','22342220','7471330999',2),(5,'Carreto','l22010417@chilpancingo.tecnm.mx',1,'96a2d6e6-c692-49e2-8294-126c5b8d16d8.jpg','Karla','22010417','7171890054',3),(6,'Hernández Hernández','l22520217@chilpancingo.tecnm.mx',1,'35a125b8-dc08-4cff-b72f-76eb778e3e64.jpg','Cintya','22520217','7271880329',4),(7,'Pérez Pérez','l22520101@chilpancingo.tecnm.mx',1,'4aca2753-3cd8-44d7-a521-1224ba4853d7.jfif','Perla','22520101','7472993871',5);
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-11 17:32:09
