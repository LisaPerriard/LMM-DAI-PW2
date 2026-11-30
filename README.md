# LMM-DAI-PW2

[Protocol spécification.](ProtocolSpecification.md)

Build commands:

Replace all `<user>` in the following instructions with your github username.

Log into ghrc via docker and your account, using a new github token as your password.

`````powershell
docker login ghcr.io -u <user>
`````

Build and upload your image to the github server.

````powershell
docker build -t dai_pw2 .

docker tag dai_pw2 ghcr.io/cerveau23/dai_pw2:1.0
docker tag dai_pw2 ghcr.io/cerveau23/dai_pw2:latest

docker push ghcr.io/cerveau23/dai_pw2:1.0
docker push ghcr.io/cerveau23/dai_pw2:latest
````

The Maven lifecycle is run by Docker during the building process.

---

