USE eventostec;
SET FOREIGN_KEY_CHECKS=0;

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

SET FOREIGN_KEY_CHECKS=1;

