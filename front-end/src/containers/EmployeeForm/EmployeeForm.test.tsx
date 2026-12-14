import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import "@testing-library/jest-dom"; // import jest-dom matchers
import EmployeeForm from "./EmployeeForm"; // adjust path as needed
import { employee1 } from "../../services/mockEmployees";
import { MemoryRouter } from "react-router-dom";

const renderForm = () =>
  render(
    <MemoryRouter>
      <EmployeeForm />
    </MemoryRouter>
  );

describe("EmployeeForm", () => {
  it("renders required input fields", () => {
    renderForm();
    expect(screen.getByLabelText(/first name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/last name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/phone/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/address/i)).toBeInTheDocument();
  });

  it("allows user to fill out required fields and submit", async () => {
    renderForm();
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/first name/i), employee1.firstName);
    await user.type(screen.getByLabelText(/last name/i), employee1.lastName);
    await user.type(screen.getByLabelText(/email/i), employee1.email);
    await user.type(screen.getByLabelText(/phone/i), employee1.phone);
    await user.type(screen.getByLabelText(/address/i), employee1.address ?? "");

    const submitButton = screen.getByRole("button", { name: /submit/i });
    expect(submitButton).toBeEnabled();

    await user.click(submitButton);
  });
  it("shows validation errors for empty required fields", async () => {
    renderForm();
    const user = userEvent.setup();

    const submitButton = screen.getByRole("button", { name: /submit/i });

    await user.click(submitButton);

    for (const field of [/first name/i, /last name/i, /email/i, /phone/i]) {
      expect(screen.getByText(field, { selector: "label" })).toHaveTextContent(
        /\*required/i
      );
    }
    expect(
      screen.getByText(/address/i, { selector: "label" })
    ).not.toHaveTextContent(/\*required/i);
  });
});
