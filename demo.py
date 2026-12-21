"""Match a selected excerpt to the original fictional proposal."""
import argparse

from ai_agents.evaluation_agent.final.selection import pieces


def main():
    parser = argparse.ArgumentParser(description="가상 제안서에서 선택한 근거 구간을 확인합니다.")
    parser.add_argument("--id", default="w0002", help="근거 ID")
    args = parser.parse_args()
    proposal = "시범 공급 제안서\n  납품 기한은 7일입니다.\n  설치 후 30일간 유지보수를 지원합니다."
    options = {
        f"w{index:04d}": (start, end)
        for index, (_, start, end) in enumerate(pieces(proposal), start=1)
    }
    print(proposal)
    print("선택 가능한 구간", ", ".join(options))
    if args.id not in options:
        parser.error("문서에 없는 근거 ID입니다.")
    start, end = options[args.id]
    print(f"{args.id} [{start}, {end}) → {proposal[start:end]}")


if __name__ == "__main__":
    main()
