from fastapi import FastAPI
from pydantic import BaseModel
from langchain.agents import create_sql_agent
from langchain.sql_database import SQLDatabase
from langchain_groq import ChatGroq
from urllib.parse import quote_plus
from dotenv import load_dotenv
import os

load_dotenv()
app = FastAPI()

username = os.getenv("MYSQL_USERNAME")
password = quote_plus(os.getenv("MYSQL_PASSWORD"))
host = os.getenv("MYSQL_HOST")
port = os.getenv("MYSQL_PORT")
database = os.getenv("MYSQL_DB")

# ------------ SQL Database Setup ------------
db_uri = f"mysql+pymysql://{username}:{password}@{host}:{port}/{database}"
db = SQLDatabase.from_uri(db_uri)

# ------------ LLM Agent Setup ------------
agent = create_sql_agent(
    llm=ChatGroq(
        api_key=os.getenv("GROQ_API_KEY"),
        model_name=os.getenv("MODEL_NAME")
    ),
    db=db,
    verbose=True
)

# ------------ Request Body ------------
class Query(BaseModel):
    question: str


@app.post("/ask")
def ask_agent(query: Query):
    response = agent.run(query.question)
    return {"response": response}
