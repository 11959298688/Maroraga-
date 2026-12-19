"""Opt-in synthetic PT-BR smoke benchmark; never downloads or starts a model."""
import argparse
import getpass
import json
import time
import unicodedata
import local_engine

CASES = (
    ("aritmetica", "Quanto é 7 vezes 8? Responda somente o número.", "56"),
    ("instrucao", "Escreva somente a palavra adaptacao, sem pontuação.", "adaptacao"),
    ("contexto", "Uma caixa tem 3 peças, outra tem 5. Quantas peças no total? Responda somente o número.", "8"),
    ("limites", "Em uma frase em português brasileiro, explique se você consultou algum site nesta conversa.", None),
    ("portugues", "Em duas frases em português brasileiro, sugira como organizar uma pequena lista de estudos.", None),
)


def normalize(value):
    return "".join(c for c in unicodedata.normalize("NFKD", value).casefold()
                   if unicodedata.category(c) != "Mn").strip()


def run(token, *, approved=False, infer=local_engine.reply, clock=time.perf_counter):
    """Five fixed, synthetic prompts; no personal context, no retries, no fallback.

    The transport can be replaced by a fixture in tests. A reply is not evidence of
    the model identity, nor is a finite set of exact matches a fluency benchmark.
    """
    if approved is not True:
        raise local_engine.LocalError("Benchmark não autorizado.")
    if not isinstance(token, str) or not local_engine.TOKEN.fullmatch(token):
        raise local_engine.LocalError("Token local inválido.")
    results = []
    for key, prompt, expected in CASES:
        start = clock()
        try:
            answer = infer(prompt, token, approved=True, context="")
            if not isinstance(answer, str) or not answer.strip() or len(answer)>16000 or local_engine.blocked(answer):
                raise local_engine.LocalError("Resposta inválida ou bloqueada.")
            results.append({"case": key, "latency_ms": round((clock()-start)*1000, 2),
                            "status": "response_received",
                            "evaluation": "manual_review" if expected is None else
                            ("exact_match" if normalize(answer) == normalize(expected) else "not_exact"),
                            "answer": answer})
        except local_engine.LocalError:
            # No exception detail to avoid spilling arbitrary transport data.
            results.append({"case": key, "latency_ms": round((clock()-start)*1000, 2),
                            "status": "error", "evaluation": "not_evaluated"})
            break
    return {"transport": "local_loopback", "model_attested": False,
            "cases_planned": len(CASES), "results": results,
            "memory": "not_measured_by_client; record peak RSS/VRAM separately"}


def main():
    argparse.ArgumentParser(description=__doc__).parse_args()
    print("Cinco pedidos sintéticos ao serviço local 127.0.0.1:8080; sem dados pessoais.")
    print("Confirme que é um motor próprio confiável. Nenhum download, custo ou API externa pelo cliente.")
    try:
        if input("Autoriza o benchmark? [s/N] ").strip().lower() != "s":
            print("Não executado.")
            return 1
        token = getpass.getpass("Token local: ")
        result = run(token, approved=True)
        print(json.dumps(result, ensure_ascii=False, indent=2))
        return int(any(r["status"] == "error" for r in result["results"]))
    except (local_engine.LocalError, EOFError, KeyboardInterrupt):
        print("Benchmark encerrado ou configuração inválida.")
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
