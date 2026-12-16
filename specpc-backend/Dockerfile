FROM python:3.12-slim

WORKDIR /code

COPY ./specpc-backend/requirements.txt /code/requirements.txt
RUN pip install --no-cache-dir --upgrade -r /code/requirements.txt

COPY ./specpc-backend/app /code/app
COPY ./models /code/models

EXPOSE 8000

CMD ["fastapi", "run", "app/main.py", "--host", "0.0.0.0", "--port", "8000"]