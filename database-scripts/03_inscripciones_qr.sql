USE eventostec;
SET FOREIGN_KEY_CHECKS=0;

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

SET FOREIGN_KEY_CHECKS=1;

