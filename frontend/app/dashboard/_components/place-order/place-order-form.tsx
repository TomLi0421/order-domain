"use client";

import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field";
import { zodResolver } from "@hookform/resolvers/zod";
import { cn } from "cn";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { Input } from "@/components/ui/input";
import { OrderSide } from "@/features/order/types";
import { createOrder } from "@/features/order/actions";
import { useAccount } from "@/context/AccountContext";
import { useRouter } from "next/navigation";

const placeOrderSchema = z.object({
  tradeSide: z.enum(OrderSide),
  quantity: z.number().min(1).nullable(),
  price: z.number().min(1).nullable(),
});

type PlaceOrderFormValues = z.infer<typeof placeOrderSchema>;

export default function PlaceOrderForm() {
  const router = useRouter();
  const { accountId } = useAccount();
  const { control, handleSubmit, reset } = useForm<PlaceOrderFormValues>({
    resolver: zodResolver(placeOrderSchema),
    defaultValues: {
      tradeSide: OrderSide.BUY,
      quantity: null,
      price: null,
    },
    mode: "onBlur",
  });

  const onSubmit = async (data: PlaceOrderFormValues) => {
    const { tradeSide, quantity, price } = data;

    if (accountId === null || quantity === null || price === null) return;

    await createOrder({
      accountId,
      symbol: "AAPL",
      side: tradeSide,
      quantity,
      price,
    });

    router.refresh();
    reset();
  };

  return (
    <Card className="border-border">
      <CardHeader>
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Place Order
        </CardTitle>
      </CardHeader>

      <CardContent>
        <form id="place-order-form" onSubmit={handleSubmit(onSubmit)}>
          <FieldGroup>
            {/* Trade Side */}
            <Controller
              name="tradeSide"
              control={control}
              render={({ field }) => (
                <Field
                  orientation="horizontal"
                  className="grid grid-cols-2 gap-2"
                >
                  <Button
                    type="button"
                    variant={
                      field.value === OrderSide.BUY ? "default" : "outline"
                    }
                    className={cn(
                      "py-2 rounded-md h-8 text-xs font-semibold uppercase text-muted-foreground cursor-pointer",
                      field.value === OrderSide.BUY &&
                        "bg-buy text-white hover:bg-buy/90",
                    )}
                    onClick={() => field.onChange(OrderSide.BUY)}
                  >
                    Buy
                  </Button>
                  <Button
                    type="button"
                    variant={
                      field.value === OrderSide.SELL ? "default" : "outline"
                    }
                    className={cn(
                      "py-2 rounded-md h-8 text-xs font-semibold uppercase text-muted-foreground cursor-pointer",
                      field.value === OrderSide.SELL &&
                        "bg-sell text-white hover:bg-sell/90",
                    )}
                    onClick={() => field.onChange(OrderSide.SELL)}
                  >
                    Sell
                  </Button>
                </Field>
              )}
            />

            {/* Quantity */}
            <Controller
              name="quantity"
              control={control}
              render={({ field, fieldState }) => (
                <Field>
                  <FieldLabel className="text-xs font-medium text-muted-foreground">
                    Quantity
                  </FieldLabel>
                  <Input
                    {...field}
                    value={field.value ?? ""}
                    id="quantity"
                    type="number"
                    aria-label="Quantity"
                    min={1}
                    className="border-border bg-secondary text-xs font-normal text-muted-foreground"
                    autoComplete="off"
                    onChange={(event) => {
                      const value = event.target.valueAsNumber;
                      field.onChange(
                        event.target.value === "" || Number.isNaN(value)
                          ? null
                          : value,
                      );
                    }}
                  />

                  {/* TODO: style error message */}
                  {fieldState.invalid && (
                    <FieldError errors={[fieldState.error]} />
                  )}
                </Field>
              )}
            />

            {/* Price */}
            <Controller
              name="price"
              control={control}
              render={({ field, fieldState }) => (
                <Field>
                  <FieldLabel className="text-xs font-medium text-muted-foreground">
                    Price
                  </FieldLabel>
                  <Input
                    {...field}
                    value={field.value ?? ""}
                    id="price"
                    type="number"
                    aria-label="Price"
                    min={1}
                    className="border-border bg-secondary text-xs font-normal text-muted-foreground"
                    autoComplete="off"
                    onChange={(event) => {
                      const value = event.target.valueAsNumber;
                      field.onChange(
                        event.target.value === "" || Number.isNaN(value)
                          ? null
                          : value,
                      );
                    }}
                  />

                  {/* TODO: style error message */}
                  {fieldState.invalid && (
                    <FieldError errors={[fieldState.error]} />
                  )}
                </Field>
              )}
            />
          </FieldGroup>
        </form>
      </CardContent>

      <CardFooter className="border-t-0 pt-0">
        <Field>
          <Button
            type="submit"
            form="place-order-form"
            className="py-2 rounded-md w-full text-xs bg-primary font-semibold cursor-pointer"
          >
            Place Order
          </Button>
          <FieldDescription className="text-[10px] font-normal text-muted-foreground">
            Symbol fixed: AAPL - limit only
          </FieldDescription>
        </Field>
      </CardFooter>
    </Card>
  );
}
