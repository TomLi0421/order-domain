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
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { useAccount } from "@/context/AccountContext";
import { cancelOrder } from "@/features/order/actions";
import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";

const cancelOrderSchema = z.object({
  orderId: z.number().nullable(),
});

type CancelOrderFormValues = z.infer<typeof cancelOrderSchema>;

export default function CancelOrderForm() {
  const router = useRouter();
  const { accountId } = useAccount();
  const { control, handleSubmit, reset } = useForm<CancelOrderFormValues>({
    resolver: zodResolver(cancelOrderSchema),
    defaultValues: {
      orderId: null,
    },
    mode: "onBlur",
  });

  const onSubmit = async (data: CancelOrderFormValues) => {
    const { orderId } = data;
    if (orderId === null || accountId === null) return;

    const res = await cancelOrder({
      orderId,
      accountId,
    });

    router.refresh();
    if (!res) return;

    reset();
  };

  return (
    <Card className="border-border">
      <CardHeader>
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Cancel order
        </CardTitle>
      </CardHeader>

      <CardContent>
        <form id="cancel-order-form" onSubmit={handleSubmit(onSubmit)}>
          <FieldGroup>
            <Controller
              name="orderId"
              control={control}
              render={({ field }) => (
                <Field>
                  <FieldLabel
                    htmlFor="cancel-order-id"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Order ID
                  </FieldLabel>
                  <div className="flex gap-2">
                    <Input
                      {...field}
                      value={field.value ?? ""}
                      onChange={(event) => {
                        const value = event.target.valueAsNumber;
                        field.onChange(
                          event.target.value === "" || Number.isNaN(value)
                            ? null
                            : value,
                        );
                      }}
                      id="cancel-order-id"
                      type="number"
                      className="border-border bg-secondary text-xs font-normal text-muted-foreground"
                      autoComplete="off"
                    />

                    <Button
                      type="submit"
                      className="px-4 py-2 rounded-md cursor-pointer bg-destructive text-white hover:bg-destructive/90"
                    >
                      Cancel
                    </Button>
                  </div>
                </Field>
              )}
            />
          </FieldGroup>
        </form>
      </CardContent>

      <CardFooter className="border-t-0 pt-0">
        <FieldDescription className="text-[10px] font-normal text-muted-foreground">
          <span className="uppercase">Pending</span> only · must own order
        </FieldDescription>
      </CardFooter>
    </Card>
  );
}
