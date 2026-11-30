# LMM-DAI-PW2

[Protocol spécification.](ProtocolSpecification.md)

## Build commands:

Replace all `<user>` in the following instructions with your github username.

Log into ghrc via docker and your account, using a new github token as your password.

`````powershell
docker login ghcr.io -u <user>
`````

Build and upload your image to the github server.

````powershell
docker build -t dai_pw2 .

docker tag dai_pw2 ghcr.io/<user>/dai_pw2:1.0
docker tag dai_pw2 ghcr.io/<user>/dai_pw2:latest

docker push ghcr.io/cerveau23/dai_pw2:1.0
docker push ghcr.io/cerveau23/dai_pw2:latest
````

The Maven lifecycle is run by Docker during the building process.

The image on the repo has been uploaded using the `publish docker` workflow action on github.

---

## Run commands:

To run the program, simply download the `compose.yaml` and run the following commands from the folder with the compose file:

````powershell
docker compose up
docker compose run --rm client
````

To run the program without using `compose`, download the image using:

````powershell
docker pull ghcr.io/lisaperriard/dai_pw2:latest
````

Then create a network:

````powershell
docker network create dai-network
````

Launch the server:

````powershell
docker run -d --rm \
    --name dai-server \
    --network dai-network \
    ghcr.io/lisaperriard/dai_pw2:latest server
````

Launch the client:

````powershell
docker run -it --rm \
    --network dai-network \
    ghcr.io/lisaperriard/dai_pw2:latest client --host dai-server --port 5000
````
This command can be repeated in multiple terminals to instantiate multiple clients.

Clean up once you stop the server:
````powershell
docker stop dai-server
docker network rm dai-network
````
[Protocol spécification.](ProtocolSpecification.md)

## Build commands:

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

## Run commands:

To run the program, simply download the `compose.yaml` and run the following commands from the folder with the compose file:

````powershell
docker compose up
docker compose run --rm client
````

To run the program without using `compose`, download the image using:

````powershell
docker pull ghcr.io/cerveau23/dai_pw2:latest
````

Then create a network:

````powershell
docker network create dai-network
````

Launch the server:

````powershell
docker run -d --rm \
    --name dai-server \
    --network dai-network \
    ghcr.io/cerveau23/dai_pw2:1.0 server
````

Launch the client:

````powershell
docker run -it --rm \
    --network dai-network \
    ghcr.io/cerveau23/dai_pw2:1.0 client --host dai-server --port 5000
````
This command can be repeated in multiple terminals to instantiate multiple clients.

Clean up once you stop the server:
````powershell
docker stop dai-server
docker network rm dai-network
````